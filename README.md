# Lösungen und Vorlagen der POS Lernwerkstatt

**Privat.** Enthält die Musterlösungen. Nichts aus `exercises/*/solution/` darf in ein öffentliches Repository.

| Ordner | Inhalt |
|---|---|
| `seed/` | Prüfungs-Seed (Herbsttermin 2026-09) mit Java 25, Build-Ordner im Projekt |
| `exercises/<id>/` | Eine Aufgabe: `exercise.json`, `starter/` (für Schüler:innen), `solution/` (Musterlösung), `grading/` (Bewertungstests, nur automatisch bewertete Aufgaben) |
| `autograder/` | `autograder.py` für Classroom50 (gemeinsam für alle automatisch bewerteten Aufgaben) |
| `scripts/` | `assemble.py` baut daraus Vorlage-Repos, Lösungsprojekte und Bewertungs-Bundles |

```sh
python3 scripts/assemble.py vorlage  jpa-01-fahrradverleih out/vorlage    # Inhalt für vorlage-jpa-01-fahrradverleih
python3 scripts/assemble.py solution jpa-01-fahrradverleih out/loesung    # Vorlage + Musterlösung
python3 scripts/assemble.py bundle   jpa-01-fahrradverleih out/bundle     # für classroom50/lernwerkstatt/autograders/<slug>/
```
