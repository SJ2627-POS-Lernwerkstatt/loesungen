#!/usr/bin/env bash
# Publishes an exercise to students: creates the public template repo vorlage-<id> from the
# assembled starter and registers the Classroom50 assignment (Java 25).
#
#   scripts/publish.sh <id> "<title>" "<description>"
#
# Autograded exercises (grading: auto) need their bundle in classroom50 first (assemble.py bundle).
# Teacher-graded exercises get a zero-point "run" test: ./gradlew test must pass.
set -euo pipefail

ORG=SJ2627-POS-Lernwerkstatt
CLASSROOM=lernwerkstatt
id=$1 title=$2 description=$3
root=$(cd "$(dirname "$0")/.." && pwd)
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

python3 "$root/scripts/assemble.py" vorlage "$id" "$work/repo"
(cd "$work/repo" && git init -q -b main && git add -A && git commit -q -m "Vorlage: $title")
gh repo create "$ORG/vorlage-$id" --public --description "Vorlage für die Übung „${title}“ (POS Lernwerkstatt)" \
    --source "$work/repo" --push
gh api -X PATCH "repos/$ORG/vorlage-$id" -F is_template=true --jq '.full_name + " is_template=" + (.is_template|tostring)'

echo '{"runs-on": "ubuntu-latest", "java": "25"}' > "$work/runtime.json"
gh teacher assignment add "$ORG" "$CLASSROOM" "$id" --name "$title" --description "$description" \
    --template "$ORG/vorlage-$id" --runtime "$work/runtime.json"

grading=$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1]))["grading"])' "$root/exercises/$id/exercise.json")
if [ "$grading" = teacher ]; then
  gh teacher assignment test add "$ORG" "$CLASSROOM" "$id" --name "Eigene Tests laufen" --type run \
      --run "bash ./gradlew test --console=plain --no-daemon" --points 0
fi
echo "Accept link: https://classroom50.org/$ORG/$CLASSROOM/assignments/$id/accept"
