#!/usr/bin/env python3
"""Builds exercise projects and grading bundles from the seed.

Every exercise lives in exercises/<id>/:
  exercise.json   {"subprojects": ["Aufgabe1_ORMapping"], "grading": "auto" | "teacher"}
  starter/        files added to the seed for students (optional)
  solution/       the sample solution, added on top of starter/ (never published)
  grading/        autograded exercises only: grading tests (*.java) and weights.json

Usage:
  assemble.py vorlage  <id> <out>   seed + starter: content of the vorlage-<id> template repo
  assemble.py solution <id> <out>   seed + starter + solution
  assemble.py bundle   <id> <out>   autograder.py + config + grading tests for Classroom50
"""

import json
import re
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SEED = ROOT / "seed"
EXERCISES = ROOT / "exercises"
AUTOGRADER = ROOT / "autograder" / "autograder.py"
ALL_SUBPROJECTS = ["Aufgabe1_ORMapping", "Aufgabe2_BusinessService", "Aufgabe3_RestfulApi"]
# Root package of each subproject; grading tests go to <package>/grading.
PACKAGES = {"Aufgabe1_ORMapping": "ormapping", "Aufgabe2_BusinessService": "businessservice",
            "Aufgabe3_RestfulApi": "restfulapi"}


def load_exercise(exercise_id: str) -> tuple[Path, dict]:
    folder = EXERCISES / exercise_id
    config_file = folder / "exercise.json"
    if not config_file.is_file():
        sys.exit(f"no exercise {exercise_id!r} ({config_file} missing)")
    config = json.loads(config_file.read_text())
    unknown = set(config["subprojects"]) - set(ALL_SUBPROJECTS)
    if unknown or not config["subprojects"]:
        sys.exit(f"{config_file}: subprojects must be a non-empty subset of {ALL_SUBPROJECTS}")
    return folder, config


def fresh_dir(out: Path):
    if out.exists() and any(out.iterdir()):
        sys.exit(f"{out} exists and is not empty")
    out.mkdir(parents=True, exist_ok=True)


def overlay(src: Path, dest: Path):
    if src.is_dir():
        shutil.copytree(src, dest, dirs_exist_ok=True, ignore=shutil.ignore_patterns(".DS_Store"))


def reduced_seed(subprojects: list[str], out: Path):
    """Copies the seed and drops the subprojects (and their readme parts) the exercise does not use."""
    fresh_dir(out)
    shutil.copytree(SEED, out, dirs_exist_ok=True, ignore=shutil.ignore_patterns(".DS_Store", ".gradle", "build"))
    dropped = [s for s in ALL_SUBPROJECTS if s not in subprojects]
    for name in dropped:
        shutil.rmtree(out / name)

    settings = out / "settings.gradle.kts"
    text = settings.read_text()
    for name in dropped:
        text = text.replace(f'include("{name}")\n', "")
    settings.write_text(text)

    # readme.adoc has one "== Part N / Aufgabe N" section per subproject.
    readme = out / "readme.adoc"
    parts = re.split(r"(?m)^(?=== )", readme.read_text())
    keep = [p for p in parts if not any(p.startswith(f"== Part {ALL_SUBPROJECTS.index(n) + 1} ") for n in dropped)]
    readme.write_text("".join(keep))


def vorlage(exercise_id: str, out: Path):
    folder, config = load_exercise(exercise_id)
    reduced_seed(config["subprojects"], out)
    overlay(folder / "starter", out)


def solution(exercise_id: str, out: Path):
    folder, _ = load_exercise(exercise_id)
    vorlage(exercise_id, out)
    overlay(folder / "solution", out)


def bundle(exercise_id: str, out: Path):
    folder, config = load_exercise(exercise_id)
    grading = folder / "grading"
    if config.get("grading") != "auto" or not grading.is_dir():
        sys.exit(f"{exercise_id} is not autograded (needs grading: auto and a grading/ folder)")
    if len(config["subprojects"]) != 1:
        sys.exit("autograding supports exactly one subproject")
    subproject = config["subprojects"][0]
    fresh_dir(out)
    shutil.copy2(AUTOGRADER, out / "autograder.py")
    shutil.copytree(grading, out / "grading", ignore=shutil.ignore_patterns(".DS_Store"))
    (out / "config.json").write_text(json.dumps({
        "subproject": subproject,
        "package": f"{PACKAGES[subproject]}.grading",
    }, indent=2) + "\n")


def main():
    commands = {"vorlage": vorlage, "solution": solution, "bundle": bundle}
    if len(sys.argv) != 4 or sys.argv[1] not in commands:
        sys.exit(__doc__)
    commands[sys.argv[1]](sys.argv[2], Path(sys.argv[3]).resolve())


if __name__ == "__main__":
    main()
