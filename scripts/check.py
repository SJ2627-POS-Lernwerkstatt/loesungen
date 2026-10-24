#!/usr/bin/env python3
"""Checks an autograded exercise end to end with the real autograder.

  check.py <id> [--quick]

1. sample solution          -> full score
2. vorlage (starter only)   -> 0 points, release explains that the tests could not run
3. every mutant in exercises/<id>/mutants.json -> exactly the listed tests fail
   (a mutant is the solution with one text replacement, e.g. a missing constraint)

--quick skips the mutants. Exits 1 on the first mismatch.
"""

import json
import os
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ASSEMBLE = ROOT / "scripts" / "assemble.py"


def assemble(kind: str, exercise: str, out: Path):
    subprocess.run([sys.executable, str(ASSEMBLE), kind, exercise, str(out)], check=True)


def autograde(project: Path, bundle: Path) -> tuple[dict, str]:
    env = dict(os.environ, CLASSROOM50_BUNDLE_DIR=str(bundle), CLASSROOM="check", ASSIGNMENT="check",
               SUBMISSION_TAG="submit/check", COMMIT_URL="local", RELEASE_URL="local", OWNER="check")
    proc = subprocess.run([sys.executable, str(bundle / "autograder.py")], cwd=project, env=env,
                          capture_output=True, text=True)
    if proc.returncode != 0:
        sys.exit(f"autograder exited {proc.returncode}:\n{proc.stdout[-3000:]}\n{proc.stderr[-3000:]}")
    result = json.loads((project / "result.json").read_text(encoding="utf-8"))
    return result, (project / "release-body.md").read_text(encoding="utf-8")


def failed(result: dict) -> set[str]:
    return {t["test-name"] for t in result["tests"] if not t["passed"]}


def expect(ok: bool, what: str, body: str = ""):
    print(("ok    " if ok else "FAIL  ") + what)
    if not ok:
        print(body)
        sys.exit(1)


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    if len(args) != 1:
        sys.exit(__doc__)
    exercise = args[0]
    quick = "--quick" in sys.argv

    with tempfile.TemporaryDirectory(prefix="check-") as tmp:
        tmp = Path(tmp)
        bundle = tmp / "bundle"
        assemble("bundle", exercise, bundle)
        weights = json.loads((bundle / "grading" / "weights.json").read_text(encoding="utf-8"))

        solution = tmp / "solution"
        assemble("solution", exercise, solution)
        result, body = autograde(solution, bundle)
        expect(result["score"] == result["max-score"] == sum(weights.values()) and len(result["tests"]) == len(weights),
               f"solution: {result['score']} / {result['max-score']}", body)

        vorlage = tmp / "vorlage"
        assemble("vorlage", exercise, vorlage)
        result, body = autograde(vorlage, bundle)
        expect(result["score"] == 0 and "konnten nicht laufen" in body, f"vorlage: {result['score']} points", body)

        mutants_file = ROOT / "exercises" / exercise / "mutants.json"
        if quick or not mutants_file.is_file():
            return
        for mutant in json.loads(mutants_file.read_text(encoding="utf-8")):
            project = tmp / "mutant"
            shutil.rmtree(project, ignore_errors=True)
            shutil.copytree(solution, project, ignore=shutil.ignore_patterns("build", ".gradle"))
            source = project / mutant["file"]
            text = source.read_text(encoding="utf-8")
            if mutant["find"] not in text:
                sys.exit(f"mutant {mutant['name']!r}: {mutant['find']!r} not found in {mutant['file']}")
            source.write_text(text.replace(mutant["find"], mutant["replace"], 1), encoding="utf-8")
            result, body = autograde(project, bundle)
            expected = set(mutant["fails"]) if mutant["fails"] != "all" else set(weights)
            expect(failed(result) == expected, f"mutant {mutant['name']}: fails {sorted(failed(result))}", body)


if __name__ == "__main__":
    main()
