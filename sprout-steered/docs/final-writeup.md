# Final Write-up
<!-- Assembled with /final-writeup on Dec 2. Sections 1–7 were drafted by Claude from the docs and code.
Sections marked (YOU) must be in your own words. Due Wed Dec 9. -->

**Name:** Example Student (instructor example) · **Project:** Sprout 🌱 (Dealer's Choice: plant care tracker) ·
**Repo:** https://github.com/cassmbautista/csc110-example-sprout/tree/main/sprout-steered *(not pushed yet, see section 6)*

## 1. Overview
Sprout is a Java Swing desktop app for someone with lots of houseplants who keeps forgetting which ones need water.
You group plants by room, give each plant a "water every N days" interval, and log care (Water, Fertilize, Repot) with
an optional note. Instead of real dates, the app has a **"Today is Day N"** counter and a **Next Day** button, so each
plant's status (**Overdue / Due Today / OK**) can change in a couple of clicks during a demo. Search, filters, a summary
bar, and save/reopen through `data/sprout.txt` make it usable day to day.

![Sprout main window, sample data on Day 12](images/app-main.png)

## 2. Requirements and how I met them
"#N" points to the manual test checklist in [`02-project-plan.md`](02-project-plan.md#manual-test-checklist).

| Requirement | How it's met | How to test it |
|---|---|---|
| 3+ kinds of data objects in `ArrayList`s, linked | `Room`, `Plant`, `CareEvent`. `Garden` owns `ArrayList<Room>` and `ArrayList<Plant>`. Each `Plant` points to its `Room` and owns an `ArrayList<CareEvent>` (D9, D14). | Launch (#1): 3 rooms, 7 plants, each plant's history shows on the right. |
| Add, edit, remove main data | Rooms: Add / Rename / Delete. Plants: Add / Edit / Delete (`PlantDialog`). Care events: Log Care (`CareDialog`) / Delete Event. | #3 add plant, #6 edit plant, #11 delete event, #13 delete plant. |
| Validation with clear messages | `Garden` checks every rule and returns the message the UI shows (D15): blank names, `\|` in text, duplicates ignoring case/spaces (with a suggestion like "Kitchen Pothos"), interval 1–365, care day 1..today, "Any room" reserved. | #2, #4, #5, #9; also try interval `366` or a room named "any room". |
| 2+ consistency rules | (1) A room with plants can't be deleted. (2) Deleting a plant deletes its history (D14). (3) Last watered is worked out from the log, so it can't go backwards (D3). (4) Unique names; a rename keeps its history. (5) Day only goes forward (D10). | #12, #13, #10, #6, #14. |
| Search by name + at least one filter | `Garden.search(text, room, status)`: name "contains" ignoring capitals, plus Room and Status filters, all at once. | #7: search "pot" + Kitchen + Overdue. |
| Calculated summaries, never double-count | Summary bar: count per status, events by type, most overdue plant + days, plants per room in the Rooms list. Each is one loop over the data. | #8, #13, #14; JUnit `summariesCountEachPlantOnceAndEveryEvent`. |
| Save and reopen everything | `SproutFile` writes DAY, rooms, plants, and events to `data/sprout.txt` (Save button + save on close). Loading uses Garden's own methods, so bad lines are skipped and counted (D8, D19–D22). | #16, #17, #18, #19; JUnit `saveThenLoadGivesSameGarden`. |
| Demo story (3–5 min) | Demo story in the project plan, built on the Day 12 sample file. | Follow "Demo story" in `02-project-plan.md`. |
| My own: day counter, status, notes, history | Day label + Next Day (F4), Status column (F5), notes on care events, and a History panel with the newest logged event on top (D13). | #8, #14. |
| Sample data file for the instructor | `data/sprout.txt` (Day 12, 3 rooms, 7 plants, 10 care events). | #1. |

## 3. Architecture
Full design, class diagram, and "where each rule lives" table: [`03-class-design.md`](03-class-design.md).

- **Model (no Swing):** `Room` (a name), `CareEvent` (type, day, note), `Plant` (name, room, interval, its own
  history; calculates last watered, status, days overdue), and **`Garden`**, the manager that owns the lists and
  today's day and checks every rule.
- **Save/load:** `SproutFile` turns a Garden into `data/sprout.txt` and back, using Garden's own add methods.
- **UI (Swing):** `Main` loads the file and opens `MainWindow`. `PlantDialog` and `CareDialog` are the two forms.
  The UI passes **objects**, not names or row numbers (D16), and only uses `if` for screen things (D26).

**What changed from the original design:**
- D23–D29 came from clicking through the prototype and building the UI. They were added to the design doc at the time
  (for example: check the last-watered day before adding the plant, trim typed numbers, confirm before deleting).
- **Updated during this write-up:** D30/D31 (no room named "Any room", interval max 365) were in the code but missing
  from the design doc. I added the `ANY_ROOM` and `MAX_WATER_INTERVAL` constants, the `checkRoomName` helper, and two
  rows in the "Where the rules live" table.

## 4. How to run
Requires Java 21 or newer.
- **Windows:** double-click `run.bat`
- **Mac:** open Terminal in this folder → `bash run.sh`
- **Tests:** `test.bat` / `bash test.sh`
- **Sample data:** `data/sprout.txt` loads automatically: Day 12, rooms Kitchen / Bedroom / Living Room, 7 plants
  (2 Overdue, 1 Due Today, 4 OK). The app saves back to this file, so keep a copy if you want to reset the demo.

## 5. Testing
**JUnit: 26 tests, all passing** (`bash test.sh`, Dec 2). They only cover model rules, not Swing.

| Test class | Tests | What they check |
|---|---|---|
| `GardenTest` (19) | `rejectsBlankRoomName`, `rejectsDuplicateNameIgnoringCapitalsAndSpaces`, `duplicatePlantMessageSuggestsRoomPlusName`, `duplicateRoomMessageUsesExistingRoomName`, `renameDuplicateMessageUsesExistingRoomName`, `renamingToOwnNameWithNewCapitalsIsAllowed`, `roomCannotBeNamedAnyRoom` | Name rules (D4, D12, D30) and exact messages |
| | `isWholeNumberRejectsEmpty`, `isWholeNumberRejectsMinusLettersAndTooLong`, `isWholeNumberAcceptsLeadingZeros`, `intervalWithTrailingSpaceIsAccepted`, `intervalOver365IsRejected` | Number checks without try/catch (D21, D24, D31) |
| | `futureLastWateredDayAddsNoPlant`, `careOnFutureDayOrDayZeroIsRejected` | Care day 1..today; a bad day adds nothing (D5, D23) |
| | `deletingNewestWaterEventRecalculatesStatus`, `deletingRoomWithPlantsIsRejected` | Consistency rules (D3, D13) |
| | `mostOverdueTieGoesToFirstPlant`, `summariesCountEachPlantOnceAndEveryEvent`, `searchAppliesNameRoomAndStatusAtOnce` | Summaries, no double-counting, search (D11) |
| `PlantTest` (3) | `lastWateredIgnoresAnOlderLog`, `statusIsOkThenDueTodayThenOverdue`, `neverWateredIsDueToday` | Calculations on Plant (D3, D18) |
| `SproutFileTest` (3) | `saveThenLoadGivesSameGarden`, `badLineIsSkippedAndCounted`, `damagedDayLineStartsEmptyAndIsDamaged` | Save/load round trip and bad files (D8, D20). They use a temp folder so the sample file is never overwritten. |
| `SetupCheckTest` (1) | `junitRuns` | JUnit is set up |

Two tests (`mostOverdueTieGoesToFirstPlant`, `summariesCountEachPlantOnceAndEveryEvent`) were shown to **fail** when
the rule was broken on purpose, so they really guard their rules.

**How the GUI was checked (honest note):** Claude can't see or click the app. On my Mac, `screencapture` didn't work,
so I wrote a **scratch Java program outside the project** that opens the real `Main`, clicks the real buttons with
`doClick`, types into the real dialogs, reads the pop-up text, and paints the window to a PNG. The screenshot in this
write-up (`images/app-main.png`) was made that way, not with a normal screen capture. That driver is not part of the
repo, so the instructor can't rerun it. For save/load I ran it on a scratch **copy** of the project, so
`data/sprout.txt` stayed safe.

**Manual checklist results** (from the steering log; driver runs on Dec 2):

| # | Result |
|---|---|
| 1 Launch with sample data | ✅ Day 12, 7 plants, no pop-up, summaries filled in (screenshot) |
| 2 Duplicate room "kitchen " | ✅ Rejected. Found a bug: the message used my typing, not "Kitchen". Fixed in Garden with a test. |
| 5 Bad plant input | ✅ for interval 999999999 / 366 rejected and 365 accepted (D31). Ivy/day 20 and "7 " are covered by JUnit. |
| 7 Search + Room + Status | ✅ "po" + Kitchen + Overdue showed only Pothos |
| 10 Older watering | ✅ Water on Day 9 kept Basil's last watered at Day 11 |
| 11 Delete newest event | ✅ Deleting the top History row deleted the newest event |
| 14 Next Day | ✅ Most overdue went 2 → 3 → 5 days |
| 16 / 17 Save, and save on close | ✅ Save → file said `DAY\|13`; close with X → `DAY\|14` |
| 18 Missing file | ✅ "No save file found", app starts empty on Day 1 |
| 19 Ghost Fern line | ✅ "1 line was skipped…" |
| Room filter rename/delete (D27), "Any room" (D30) | ✅ Kitchen→Galley kept the filter; deleting Porch fell back to Any room; "any room" blocked |
| 3, 6, 13 Add Monstera, edit/rename, delete plant | ✅ Clicked in the real app with my click script during UI 1 (rename to its own name with new capitals allowed) |
| 4 Duplicate "pothos " | ✅ Rejected in the real app |
| 5 (rest) Interval 0, Ivy with last watered Day 20 | ✅ Both rejected in the real app; Ivy not added |
| 8 Log care with a note | ✅ Clicked in the real app during UI 2 |
| 9 Future day | ✅ Day 99 rejected in the real app; Day 0 covered by JUnit `careOnFutureDayOrDayZeroIsRejected` |
| 12 Delete room with plants | ✅ Rejected in the real app |
| 15 Tie for most overdue | ✅ In the HTML prototype (Pothos watered Day 8, tied with Fern; first one shown), and JUnit `mostOverdueTieGoesToFirstPlant`. Not clicked separately in the Swing app. |

## 6. Known issues / not finished
- **The repo is local only for now.** My instructor is publishing it to GitHub later, so the repo link above doesn't
  work yet and the tags are only on this laptop.
- **Fresh-clone test not done yet** (planned for Dec 7): `git clone` into a new folder → `bash run.sh`.
- **Should items not built:** editing a care event (delete and re-log instead) and an "unsaved changes" reminder.
  **Could:** red/yellow row colors, not built.
- Search runs when you press Enter, not while you type (D28).
- Edit Plant's duplicate-name message doesn't suggest a new name like Add does (my choice in the prototype).
- Lines skipped while loading are dropped at the next save. The app warns about this, but it doesn't keep them.
- If save on close fails (for example, a read-only folder), the error pops up and the app still closes (D29).
- There's no Undo, and the day can't go backwards (D10, by design).
- The GUI has no automated tests. GUI checks were done by hand with my scratch driver (section 5).

## 7. Concept connections
My top 3 from [`concept-map.md`](concept-map.md):
- ⭐ **Objects that hold references to other objects:** `Plant.room` (`Plant.java:12`) points to the real `Room`
  object, so a rename reaches every plant in that room. The UI hands Garden the picked object, not a name or row
  number (D16), and Garden compares with `==`.
- ⭐ **For-each loop (max loop):** `Plant.getLastWatered()` (`Plant.java:74`) loops over the plant's care events and
  keeps the largest Water day. Last watered is calculated, never stored (D3), so deleting a watering fixes the status
  automatically.
- ⭐ **Encapsulation:** every field is `private`, and `Garden.getRooms()` (`Garden.java:46`) and
  `Plant.getCareEvents()` return a copy of the list. The UI can read the data but has to go through a Garden method,
  which checks the rules, to change it (D17).

## 8. How I steered Claude (YOU)
**Moment A: hand Garden the object, not a name or a row number (D16).** This started in my plan. I wanted the History newest-first, and instead of writing a sort I asked if we could just loop backwards. Claude pointed out that then row 0 on the screen is the *last* thing in the list, so deleting "row 0" would delete the wrong event. In class design I turned that into a rule for the whole app: when the user picks a room, plant, or event, the UI passes that object to Garden, and Garden compares with `==`. Names only get looked up in search and when the loader reads the file. Claude added the case I missed, the filtered table, which is why `MainWindow.selectedPlant()` uses `shownPlants.get(row)`. Later I asked what happens if the room filter is on Kitchen and I rename or delete Kitchen, and the answer was the same rule again (D27). I checked it in the real app: deleting the top History row removed the newest event, and renaming Kitchen to Galley kept the filter on it. Concept: objects that hold references, `==` vs `.equals`.

**Moment B: "last watered" is calculated from the log, not stored (D3).** To be clear about who did what: I asked the "what happens when" questions in the proposal (what if I log a watering for an older day, does last watered go backwards?), and Claude's answer was to calculate last watered from the log instead of storing it. That became D3. My part came right after. I noticed that with nothing stored, every new plant would show "Due Today", which is annoying if you just watered them. So I suggested an optional "last watered on day" box that creates a real Water event (D6), so the log stays the only place the answer comes from. In the code it's `Plant.getLastWatered()`, a for-each max loop. I tested that deleting the newest watering makes the status go back by itself, and there's a JUnit test for it. Concept: for-each loop, accumulator / max loop.

**Moment C: code I couldn't explain (`this(1)` and `new ArrayList<Room>(rooms)`).** When Claude wrote Garden, the constructor called `this(1)` and `getRooms()` used `new ArrayList<Room>(rooms)`. Both worked and the tests passed, but we never learned either one, and I knew I'd get asked about Garden in Q&A. `Plant.getCareEvents()` already made its copy with a plain for-each loop, so I asked for Garden to do it the same way. Now `getRooms()` and `getPlants()` build a new list and add each item in a loop, and the constructor just sets its own fields. I also asked if the copy has copies of the events or the same events. It's the same objects (a shallow copy), which is why delete-by-`==` still works. Concept: encapsulation, ArrayList, for-each loop.

**How I checked the GUI (honest note):** `screencapture` didn't work on my Mac, so I couldn't take normal screenshots. I wrote a small scratch Java program *outside* the project that starts the real `Main`, clicks the real buttons with `doClick()`, types into the real dialogs, reads the pop-up messages, and paints the window to a PNG. Everything I said "worked in the app" came from that, and that's how I found the missing Status dropdown, the lowercase room-name message, and the two bugs I fixed at the end. It isn't part of the project, so my instructor can't rerun it, but you can do every check by hand with `bash run.sh`.

## 9. What I learned (YOU)
The concept that clicked the most was references. In October I thought of a variable as holding a value. Now I get that a Plant's `room` field points at one Room object, and that's why renaming works and why passing objects around is safer than passing names. The moment it clicked was realizing the save file *has* to use names, because you can't write a memory reference into a text file. So names are for the file and objects are for the running program.

What surprised me about building software was how much the planning paid off. The prototype caught real rule problems before any Java existed (like adding a plant before checking its last-watered day). I also didn't expect to break code on purpose: changing `>` to `>=` and watching the tie test fail is what convinced me the test actually checks something.

About working with an AI: it's really good at catching things I didn't think of (the damaged file getting overwritten on close was Claude's catch, not mine). But it also drifted. Its error messages didn't match the ones I approved in the prototype, and it used Java I couldn't explain. My rule ended up being: if I can't explain it, or it doesn't match what we already decided, I ask before I accept it.

## 10. With one more week I would...
I'd add **editing a care event**. Right now if I log the wrong day I have to delete and re-log it, which is fine but clunky. It would mean a `Garden.editCareEvent(plant, event, type, dayText, note)` method that reuses the same checks as `logCare`, plus setters on `CareEvent` that only Garden calls, and the History panel would get an Edit button. After that I'd do the red/yellow row colors, because they'd make the demo easier to read at a glance.

## Notes: "In my words" explanations (YOU, optional, from /explain-it)
