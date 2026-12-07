# CSC110 Example Projects: Sprout, Two Ways

Two versions of the **same final project**, a Java Swing plant care tracker called **Sprout**. Both were built with the
CSC110 Claude Code starter packet and meet the same requirements. The difference is **how the student steered Claude**.

| | [`sprout-okay/`](sprout-okay/) | [`sprout-steered/`](sprout-steered/) |
|---|---|---|
| **How it was built** | Mostly accepted Claude's suggestions, with a few corrections | Actively steered: lots of "what happens when…?", pushback, and checking |
| **Classes** | Garden, Plant, CareEvent, GardenFileStore + 2 UI | Garden, Plant, **Room**, CareEvent, SproutFile + 7 UI |
| **How things are linked** | Plants found **by name** | The UI hands Garden the **object** you clicked (`==`); names only in search and the save file |
| **"Last watered"** | Stored, plus an extra rule so an old watering can't move it backward | **Calculated** from the care log every time, so it can never be wrong |
| **Rooms** | A `String` on each plant | A `Room` object, so renaming a room reaches every plant |
| **Loading the save file** | Builds objects directly | Reuses Garden's own add methods, so bad lines hit the same rules as the app |
| **Decisions recorded** | 7 | 31 |
| **Tests** | 9 | 29 |

Neither is "wrong." The okay version works and would pass. The steered version shows what you get when every design
choice traces back to a question **you** asked.

## What to read
In each folder:
1. **`docs/steering-log.md`**: how the student directed Claude, task by task. Compare the two.
2. **`docs/decisions.md`**: every "why did you do it that way?" decision.
3. **`docs/final-writeup.md`**: the one-page write-up. **`sprout-steered/docs/slides-content.md`**: the slides.
4. **`src/`**: the code. Every class starts with a comment saying what it's responsible for.

## Run them
Each folder is a complete project. Open a terminal **in that folder**:
- **Windows:** `run.bat` · **Mac:** `bash run.sh` · Tests: `test.bat` / `bash test.sh` (Java 21+)

## Deliverable tags
Each project's milestones are tagged with a prefix:
`okay-proposal`, `okay-plan-design-prototype`, `okay-final`, and `steered-proposal`,
`steered-plan-design-prototype`, `steered-final`.

## Honesty notes
- Both are **instructor examples**, not real student work.
- The steered version was built by an AI playing a strong CSC110 student, steering a separate Claude Code session in
  real time. Its steering log credits Claude when Claude caught something first.
- Because that "student" couldn't see the screen, it checked the GUI with a small scratch program that clicked the real
  buttons. That program isn't in the repo. A real student just runs the app.
- After the build, the instructor gave the steered app a **UI polish pass**: a green theme, status colors with words,
  Water Today for one or several picked plants, Log Care and History… side by side, rooms managed in their own window,
  history shown only when asked, search as you type, first-run help, double-click to edit, and buttons that only
  turn on when they can work (`SproutTheme`, `StatusCellRenderer`, `RoomsDialog`, `HistoryDialog`, `MainWindow`, plus
  `Garden.waterToday` with 3 new tests). That pass wasn't steered, so it's **not** in the steering log or the write-up, which still describe the
  original three-panel window and 26 tests.
