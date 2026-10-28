#!/usr/bin/env python3
"""Builds exercise projects and grading bundles from the seed.

Every exercise lives in exercises/<id>/:
  exercise.json   {"subprojects": ["Aufgabe1_ORMapping"], "grading": "auto" | "teacher"}
                  Full mock exams use {"layout": "full", "grading": "teacher", "reuse": {...}} instead:
                  the Haupttermin layout with two OR-Mapping parts (see FULL_LAYOUT); "reuse" maps a
                  full-layout subproject to another exercise whose solution is copied there.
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
# Full mock exams follow the Haupttermin layout: subproject -> seed subproject it is made from.
FULL_LAYOUT = {"Aufgabe1_ORMapping": "Aufgabe1_ORMapping", "Aufgabe2_ORMapping": "Aufgabe1_ORMapping",
               "Aufgabe3_BusinessService": "Aufgabe2_BusinessService", "Aufgabe4_RestfulApi": "Aufgabe3_RestfulApi"}


def load_exercise(exercise_id: str) -> tuple[Path, dict]:
    folder = EXERCISES / exercise_id
    config_file = folder / "exercise.json"
    if not config_file.is_file():
        sys.exit(f"no exercise {exercise_id!r} ({config_file} missing)")
    config = json.loads(config_file.read_text())
    if config.get("layout") == "full":
        unknown = set(config.get("reuse", {})) - set(FULL_LAYOUT)
        if unknown:
            sys.exit(f"{config_file}: reuse keys must be subprojects of {list(FULL_LAYOUT)}")
        return folder, config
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


def copy_seed_subproject(name: str, dest: Path):
    shutil.copytree(SEED / name, dest, ignore=shutil.ignore_patterns(".DS_Store", ".gradle", "build"))


def or_mapping_part(number: int, dest: Path):
    """Seed subproject Aufgabe1_ORMapping with root package ormapping<number> (as in the Haupttermin seed)."""
    copy_seed_subproject("Aufgabe1_ORMapping", dest)
    for kind in ("main", "test"):
        java = dest / "src" / kind / "java"
        (java / "ormapping").rename(java / f"ormapping{number}")
    for file in sorted(dest.rglob("*")):
        if not file.is_file():
            continue
        text = file.read_text()
        text = re.sub(r"\bormapping\b", f"ormapping{number}", text)
        text = text.replace("ORMappingApplication", f"ORMapping{number}Application")
        text = text.replace("aufgabe1_ormapping", f"aufgabe{number}_ormapping")
        file.write_text(text)
        if "ORMappingApplication" in file.name:
            file.rename(file.with_name(file.name.replace("ORMappingApplication", f"ORMapping{number}Application")))


def full_readme(seed_readme: str) -> str:
    """Seed readme rewritten for the full layout: Part 1 and 2 OR-Mapping, Part 3 service, Part 4 REST."""
    parts = re.split(r"(?m)^(?=== )", seed_readme)
    head = [p for p in parts if not p.startswith("== Part ")]
    part = {n: next(p for p in parts if p.startswith(f"== Part {n} ")) for n in (1, 2, 3)}

    def orm(number: int) -> str:
        text = part[1].replace("== Part 1 / Aufgabe 1", f"== Part {number} / Aufgabe {number}")
        text = text.replace("Aufgabe1_ORMapping", f"Aufgabe{number}_ORMapping")
        text = re.sub(r"\bormapping\b", f"ormapping{number}", text)
        return text.replace("ORMappingApplication", f"ORMapping{number}Application")

    service = part[2].replace("Part 2 / Aufgabe 2", "Part 3 / Aufgabe 3").replace("Aufgabe2_", "Aufgabe3_")
    rest = part[3].replace("Part 3 / Aufgabe 3", "Part 4 / Aufgabe 4").replace("Aufgabe3_", "Aufgabe4_")
    first_step = next(i for i, p in enumerate(head) if p.startswith("== First Step!"))
    body = head[:first_step + 1] + [orm(1), orm(2), service, rest] + head[first_step + 1:]
    text = "".join(body)
    text = text.replace(
        "| `Aufgabe1_ORMapping`       | Put your **Aufgabe 1** solution here.\n"
        "| `Aufgabe2_BusinessService` | Put your **Aufgabe 2** solution here.\n"
        "| `Aufgabe3_RestfulApi`      | Put your **Aufgabe 3** solution here.\n",
        "| `Aufgabe1_ORMapping`       | Put your **Aufgabe 1** solution here.\n"
        "| `Aufgabe2_ORMapping`       | Put your **Aufgabe 2** solution here.\n"
        "| `Aufgabe3_BusinessService` | Put your **Aufgabe 3** solution here.\n"
        "| `Aufgabe4_RestfulApi`      | Put your **Aufgabe 4** solution here.\n")
    return text.replace('--tests "ormapping.ORMappingApplicationTest"', '--tests "ormapping1.ORMapping1ApplicationTest"')


def full_seed(out: Path):
    """The seed in the Haupttermin layout with four subprojects."""
    fresh_dir(out)
    shutil.copytree(SEED, out, dirs_exist_ok=True,
                    ignore=shutil.ignore_patterns(".DS_Store", ".gradle", "build", *ALL_SUBPROJECTS))
    or_mapping_part(1, out / "Aufgabe1_ORMapping")
    or_mapping_part(2, out / "Aufgabe2_ORMapping")
    for name, source in FULL_LAYOUT.items():
        if source != "Aufgabe1_ORMapping":
            copy_seed_subproject(source, out / name)
            build = out / name / "build.gradle.kts"
            build.write_text(build.read_text().replace(source.lower(), name.lower()))

    settings = out / "settings.gradle.kts"
    text = settings.read_text()
    includes = "".join(f'include("{name}")\n' for name in ALL_SUBPROJECTS)
    if includes not in text:
        sys.exit("seed settings.gradle.kts: include lines changed, update full_seed()")
    settings.write_text(text.replace(includes, "".join(f'include("{name}")\n' for name in FULL_LAYOUT)))
    readme = out / "readme.adoc"
    readme.write_text(full_readme(readme.read_text()))


def vorlage(exercise_id: str, out: Path):
    folder, config = load_exercise(exercise_id)
    if config.get("layout") == "full":
        full_seed(out)
    else:
        reduced_seed(config["subprojects"], out)
    overlay(folder / "starter", out)


def solution(exercise_id: str, out: Path):
    folder, config = load_exercise(exercise_id)
    vorlage(exercise_id, out)
    for name, other_id in config.get("reuse", {}).items():
        other_folder, _ = load_exercise(other_id)
        overlay(other_folder / "solution" / FULL_LAYOUT[name], out / name)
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
