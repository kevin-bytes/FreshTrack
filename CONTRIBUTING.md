# Contributing to FreshTrack

Four of us code in this repository at the same time. These rules keep us out of each other's files.

## 1. Work in your own area

Each area is a package. Change files outside your area only after telling the person who works on it.

| Area | Package(s) | Branch name |
|---|---|---|
| Produce and spoilage | `com.freshtrack.model.produce` | `feature/produce` |
| Transport and storage | `com.freshtrack.model.transport`, `com.freshtrack.model.storage` | `feature/transport-storage` |
| Data, simulation and tests | `com.freshtrack.data`, `com.freshtrack.simulation` | `feature/simulation` |
| User interface | `com.freshtrack.ui`, `src/main/resources/com/freshtrack/ui` | `feature/ui` |

Short-lived extra branches are fine too, for example `feature/ui-results-table` or `fix/batch-lost-kg`.

## 2. Daily routine

```bash
git checkout main
git pull                         # every day before you start
git checkout feature/<area>
git merge main                   # bring the latest main into your branch
# ... work, commit small steps with clear messages ...
./mvnw verify                    # must pass before you push
git push -u origin feature/<area>
```

## 3. Pull requests

- Every change reaches `main` through a pull request. **Nobody pushes to `main` directly.**
- The repository owner reviews and merges pull requests. One approval is required.
- Keep a pull request small: one feature or fix. Fill in the pull request template.
- The build check (`./mvnw verify`) must be green before merging.

## 4. Shared classes and signatures

These classes are used by more than one area. Their **public names and method signatures** match the UML class diagram (`docs/class-diagram.png`):

`Produce`, `Batch`, `SpoilageModel`, `Transport`, `Storage`, `Journey`, `JourneyLeg`, `Condition`, `Simulation`, `SimulationEngine`, `Scenario`, `Results`, `ResultsExporter`

- **Do not rename, move or delete a shared class or public method without telling the team first** (group chat plus a note in the pull request).
- Filling in a method body is fine. Adding a new public method is fine; mention it in the pull request.
- If you change a signature, update the UML in the same pull request.

## 5. Package rules (checked by `PackageBoundaryTest`)

- `ui` uses only `simulation` (through `SimulationEngine`, `Scenario`, `Results`, `Condition`). It never imports `model` or `data`.
- `model` packages never import `simulation`, `data` or `ui`.
- `simulation` and `data` never import `ui` or JavaFX.

Need something new in the UI? Add a method to `SimulationEngine` that returns plain values, instead of importing a model class.

## 6. Stubs

Unfinished methods throw `UnsupportedOperationException("TODO: Class.method")`. Replace the line with real code when you implement the method, and add a test for it.

## 7. What not to commit

Build output (`target/`), IDE settings (`.idea/`, `*.iml`, `.vscode/`, `.classpath`, `.project`, `.settings/`) and OS files (`.DS_Store`). `.gitignore` already covers them. If `git status` shows one of these, do not `git add` it.
