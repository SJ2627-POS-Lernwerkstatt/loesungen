#!/usr/bin/env python3
"""Classroom50 autograder for the Gradle exercise projects (standard library only).

Runs in the student's checkout. Bundle (CLASSROOM50_BUNDLE_DIR, built by scripts/assemble.py):
  config.json            {"subproject": "Aufgabe1_ORMapping", "package": "ormapping.grading"}
  grading/*.java         grading tests, copied into <subproject>/src/test/java/<package>/
  grading/weights.json   {"<test display name>": points}

Writes result.json (classroom50/result/v1) and release-body.md. Exits 0 whenever grading ran,
also when the student's code does not compile (score 0, compiler output in the release).
"""

import json
import os
import re
import shutil
import subprocess
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

GRADLE_TIMEOUT = 12 * 60  # the whole Classroom50 job stops after 15 minutes
MESSAGE_LIMIT = 300
BUILD_OUTPUT_LIMIT = 4000
MAX_COMPILER_ERRORS = 8


def load_bundle(bundle: Path) -> tuple[dict, dict[str, int]]:
    config = json.loads((bundle / "config.json").read_text(encoding="utf-8"))
    weights = json.loads((bundle / "grading" / "weights.json").read_text(encoding="utf-8"))
    return config, weights


def install_grading_tests(bundle: Path, workspace: Path, config: dict) -> Path:
    """Replaces whatever is in the grading package with the bundled tests; removes stale build output."""
    subproject = workspace / config["subproject"]
    target = subproject / "src" / "test" / "java" / Path(*config["package"].split("."))
    if target.exists():
        shutil.rmtree(target)
    target.mkdir(parents=True)
    for test in (bundle / "grading").glob("*.java"):
        shutil.copy2(test, target / test.name)
    # A committed build/ folder must not provide old or faked test reports.
    shutil.rmtree(subproject / "build", ignore_errors=True)
    return subproject


def run_gradle(workspace: Path, config: dict) -> tuple[int, str]:
    command = ["bash", "./gradlew", f":{config['subproject']}:test", "--tests", f"{config['package']}.*",
               "--console=plain", "--no-daemon", "--warning-mode=none", "-q"]
    try:
        proc = subprocess.run(command, cwd=workspace, capture_output=True, text=True, timeout=GRADLE_TIMEOUT)
    except subprocess.TimeoutExpired as e:
        output = (e.stdout or "") + (e.stderr or "")
        if isinstance(output, bytes):
            output = output.decode(errors="replace")
        return -1, output + f"\n\nAbgebrochen nach {GRADLE_TIMEOUT // 60} Minuten."
    return proc.returncode, proc.stdout + proc.stderr


def read_reports(subproject: Path, package: str) -> dict[str, tuple[bool, str]]:
    """Test display name -> (passed, first line of the failure message)."""
    results: dict[str, tuple[bool, str]] = {}
    for report in sorted((subproject / "build" / "test-results" / "test").glob("TEST-*.xml")):
        for case in ET.parse(report).getroot().iter("testcase"):
            if not case.get("classname", "").startswith(package + "."):
                continue
            problem = next((case.find(tag) for tag in ("failure", "error", "skipped") if case.find(tag) is not None), None)
            message = ""
            if problem is not None:
                message = "übersprungen" if problem.tag == "skipped" else short_message(problem)
            results[case.get("name", "")] = (problem is None, message)
    return results


def short_message(problem: ET.Element) -> str:
    """The assertion message on one line, without the exception class."""
    text = problem.get("message") or (problem.text or "").strip().split("\n\tat ")[0] or problem.tag
    text = re.sub(r"^[\w.$]+(Error|Exception): ", "", " ".join(text.split()))
    return text if len(text) <= MESSAGE_LIMIT else text[:MESSAGE_LIMIT - 1] + "…"


def build_errors(output: str, workspace: Path) -> str:
    """The first compiler errors (javac prints "error:" or, in a German locale, "Fehler:"), else the end of the output."""
    output = output.replace(str(workspace) + os.sep, "")
    lines = output.splitlines()
    blocks = []
    for i, line in enumerate(lines):
        if re.search(r"\.java:\d+: (error|Fehler):", line) and not line.startswith(" "):
            blocks.append("\n".join(lines[i:i + 3]))
    if blocks:
        shown = blocks[:MAX_COMPILER_ERRORS]
        more = len(blocks) - len(shown)
        text = "\n".join(shown) + (f"\n… und {more} weitere Fehler" if more else "")
    else:
        text = "\n".join(lines[-40:])
    return text[-BUILD_OUTPUT_LIMIT:]


def grade(weights: dict[str, int], reports: dict[str, tuple[bool, str]]) -> list[dict]:
    rows = []
    for name, points in weights.items():
        passed, message = reports.get(name, (False, "Test wurde nicht ausgeführt"))
        row = {"test-name": name, "passed": passed, "score": points if passed else 0, "max-score": points}
        if not passed:
            row["message"] = message
        rows.append(row)
    return rows


def cell(text: str) -> str:
    return text.replace("|", "\\|").replace("\n", " ")


def release_body(rows: list[dict], exit_code: int, output: str, ran_any: bool, workspace: Path) -> str:
    score = sum(r["score"] for r in rows)
    max_score = sum(r["max-score"] for r in rows)
    lines = [f"### Bewertung: {score} / {max_score} Punkte", ""]
    if not ran_any:
        lines += [
            "**Die Bewertungstests konnten nicht laufen.** Meist kompiliert das Projekt nicht – "
            "auch ein Fehler in deinen eigenen Tests verhindert die Bewertung. "
            "Prüfe auch, ob Packages, Klassen und Konstruktoren genau wie in der Angabe heißen.",
            "",
            "```",
            build_errors(output, workspace),
            "```",
            "",
        ]
    lines += ["| Test | Ergebnis | Punkte |", "|---|---|---|"]
    for r in rows:
        lines.append(f"| {cell(r['test-name'])} | {'✅' if r['passed'] else '❌'} | {r['score']} / {r['max-score']} |")
    failed = [r for r in rows if not r["passed"] and r.get("message")]
    if ran_any and failed:
        lines += ["", "#### Hinweise", ""]
        lines += [f"- **{cell(r['test-name'])}**: {cell(r['message'])}" for r in failed]
    if ran_any and exit_code == -1:
        lines += ["", "Die Bewertung wurde wegen Zeitüberschreitung abgebrochen."]
    return "\n".join(lines) + "\n"


def main() -> int:
    bundle = Path(os.environ.get("CLASSROOM50_BUNDLE_DIR") or Path(__file__).parent)
    workspace = Path.cwd()
    config, weights = load_bundle(bundle)

    subproject = install_grading_tests(bundle, workspace, config)
    exit_code, output = run_gradle(workspace, config)
    print(output[-20000:])  # into the job log for the teacher
    reports = read_reports(subproject, config["package"])
    rows = grade(weights, reports)
    unweighted = sorted(set(reports) - set(weights))
    if unweighted:
        print(f"::warning::tests without weight (not scored): {unweighted}", file=sys.stderr)

    result = {
        "schema": "classroom50/result/v1",
        "classroom": os.environ.get("CLASSROOM", ""),
        "assignment": os.environ.get("ASSIGNMENT", ""),
        "assignment_type": os.environ.get("ASSIGNMENT_TYPE", "individual"),
        "owner": os.environ.get("OWNER", ""),
        "submission": os.environ.get("SUBMISSION_TAG", ""),
        "commit": os.environ.get("COMMIT_URL", ""),
        "release": os.environ.get("RELEASE_URL", ""),
        "review": os.environ.get("REVIEW_URL") or os.environ.get("COMMIT_URL", ""),
        "datetime": "",  # stamped by the runner
        "score": sum(r["score"] for r in rows),
        "max-score": sum(r["max-score"] for r in rows),
        "tests": rows,
    }
    (workspace / "result.json").write_text(json.dumps(result, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    (workspace / "release-body.md").write_text(release_body(rows, exit_code, output, bool(reports), workspace), encoding="utf-8")
    return 0


if __name__ == "__main__":
    sys.exit(main())
