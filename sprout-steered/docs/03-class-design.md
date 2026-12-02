# Class Design (Data Design)
<!-- Written with /class-design (grill-me style) on Dec 2. Decisions D14–D22 explain the "why".
Keep this TRUE as the code changes: Claude reads it before every feature. -->

## Big picture
`Garden` is the manager: it owns the list of rooms, the list of plants, and today's day, and it checks **every** rule.
Each `Plant` points to its `Room` and owns its own list of `CareEvent`s (D14). The UI only *asks* Garden to do things
and shows the `String` it gets back (`""` = worked, anything else = error message, D15). `SproutFile` turns a Garden
into `data/sprout.txt` and back, using Garden's own methods so the file obeys the same rules.

**Three rules to remember:**
1. **Checks live in Garden; calculations live on the object** (D18). Status is `plant.getStatus(today)`.
2. **The UI passes objects, not names or row numbers** (D16). Name lookups only happen in search and in the loader.
3. **The UI never calls a model setter** (D17). Only Garden does, after checking. This is a convention: Java doesn't enforce it.

## Class diagram
```mermaid
classDiagram
    direction LR
    class Main {
        +main(String[] args)$
    }
    class MainWindow {
        -Garden garden
        -SproutFile file
        -ArrayList~Plant~ shownPlants
        -boolean loadWasDamaged
    }
    class SproutFile {
        -String path
        -int skippedCount
        -String loadMessage
        -boolean damaged
        +load() Garden
        +save(Garden garden) String
    }
    class Garden {
        -ArrayList~Room~ rooms
        -ArrayList~Plant~ plants
        -int today
        +addRoom(String name) String
        +addPlant(String name, Room room, String intervalText, String lastWateredText) String
        +logCare(Plant plant, String type, String dayText, String note) String
        +nextDay()
        +search(String text, Room room, String status) ArrayList~Plant~
        +isWholeNumber(String text)$ boolean
    }
    class Room {
        -String name
    }
    class Plant {
        -String name
        -Room room
        -int waterInterval
        -ArrayList~CareEvent~ careEvents
        +getStatus(int today) String
        +getLastWatered() int
    }
    class CareEvent {
        -String type
        -int day
        -String note
    }
    Main ..> MainWindow : opens
    Main ..> SproutFile : loads with
    MainWindow --> Garden : asks
    MainWindow --> SproutFile : saves with
    SproutFile ..> Garden : builds / reads
    Garden "1" o-- "*" Room : rooms
    Garden "1" o-- "*" Plant : plants
    Plant "*" --> "1" Room : is in
    Plant "1" *-- "*" CareEvent : history
```
The arrows go one way only. A Room doesn't know its plants, and a CareEvent doesn't know its plant (D14, D15).

## Classes

### `Room` (model)
**Responsibility:** A place in the house. Just a name, held in one spot so a rename reaches every plant (D9).

| Fields (all private) | Type | Meaning |
|---|---|---|
| `name` | `String` | e.g. "Kitchen" (trimmed) |

| Method | Purpose |
|---|---|
| `Room(String name)` constructor | Stores the name. No checks; Garden checks first. |
| `getName()` / `setName(String)` | Plain getter and setter. Only Garden calls `setName` (D17). |
| `toString()` | Returns the name, so a Swing dropdown can show Room objects directly. |

**CSC110 concepts shown:** class, private field, constructor, getter/setter, `toString`.

### `CareEvent` (model)
**Responsibility:** One act of care: a type, a day, and an optional note. It doesn't know which plant it belongs to (D14).

| Fields (all private) | Type | Meaning |
|---|---|---|
| `type` | `String` | One of the constants below |
| `day` | `int` | 1 to today |
| `note` | `String` | `""` if none |

| Method | Purpose |
|---|---|
| `public static final String WATER = "Water"`, `FERTILIZE = "Fertilize"`, `REPOT = "Repot"` | The only valid types. Garden checks against these. |
| `CareEvent(String type, int day, String note)` constructor | Stores the values. |
| `getType()`, `getDay()`, `getNote()` | Getters. No setters (editing an event is a Should, D7). |

**CSC110 concepts shown:** class, constructor, getters, `String` constants (`static final`).

### `Plant` (model)
**Responsibility:** One houseplant: its name, room, water interval, and its own care history. It calculates last
watered, status, and days overdue from that history, with today handed in as a parameter (D3, D18).

| Fields (all private) | Type | Meaning |
|---|---|---|
| `name` | `String` | Unique across the app (D4) |
| `room` | `Room` | A reference to a Room object (not a copy of its name) |
| `waterInterval` | `int` | ≥ 1, "water every N days" |
| `careEvents` | `ArrayList<CareEvent>` | In the order they were logged (matters for D13) |

| Method | Purpose |
|---|---|
| `public static final String OVERDUE = "Overdue"`, `DUE_TODAY = "Due Today"`, `OK = "OK"` | Status values |
| `Plant(String name, Room room, int waterInterval)` constructor | Stores the values and starts an empty history. |
| getters, plus `setName`, `setRoom`, `setWaterInterval` | Plain. Only Garden calls the setters (D17). |
| `getCareEvents()` | Returns a **shallow copy**: a new list holding the *same* event objects. The UI can't change the real list, but the selected event is still the real one, so delete-by-object with `==` works (D13). |
| `addCareEvent(CareEvent e)` / `removeCareEvent(CareEvent e)` | Only Garden calls these. Remove takes the object (D13). |
| `getLastWatered()` → `int` | Max loop over the Water events. Returns `0` if never watered (days start at 1, so 0 means "never"). |
| `getStatus(int today)` → `String` | Never watered → Due Today. Otherwise due day = last watered + interval: today > due → Overdue, equal → Due Today, else OK. |
| `getDaysOverdue(int today)` → `int` | today − due day if Overdue, otherwise 0. |
| `toString()` | Returns the name. |

**CSC110 concepts shown:** object holding a reference to another object, `ArrayList` of objects, for-each loop,
max loop, `if/else if/else`, method parameters (today), returning a copy.

### `Garden` (manager)
**Responsibility:** Owns the rooms, the plants, and today. **Every change goes through Garden, and Garden checks every
rule first.** Change methods return `""` if they worked, or else an error message (D15). Also handles search,
filters, and summaries.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `rooms` | `ArrayList<Room>` | All rooms, including empty ones |
| `plants` | `ArrayList<Plant>` | All plants |
| `today` | `int` | Current day, ≥ 1, only goes up (D10) |

| Method | Purpose |
|---|---|
| `public static final String ANY_ROOM = "Any room"`, `public static final int MAX_WATER_INTERVAL = 365` | Added with D30/D31. `ANY_ROOM` is also the Room filter's first item in `MainWindow`, so the label and the rule can't drift apart. |
| `Garden()` / `Garden(int startDay)` constructors | Empty garden on Day 1 / on a loaded day. |
| `getToday()`, `nextDay()` | Read today / add 1 to it. |
| `getRooms()`, `getPlants()` | Return **copies** of the lists (the UI can read them, not add to them). |
| `addRoom(String name)` → `String` | Checks the name, adds the room. |
| `renameRoom(Room room, String newName)` → `String` | Same name rules, skips the room itself in the duplicate check (D12). |
| `deleteRoom(Room room)` → `String` | Rejects with "Kitchen still has plants" if any plant's room `==` this room. |
| `addPlant(String name, Room room, String intervalText, String lastWateredText)` → `String` | Checks everything **first**, including a non-blank `lastWateredText` (1..today), and only then adds the plant and logs the Water event through `logCare` (D6, D23). A bad day adds nothing. |
| `editPlant(Plant plant, String newName, Room newRoom, String intervalText)` → `String` | Same rules as add, skips itself in the duplicate check (D12). History stays attached. |
| `deletePlant(Plant plant)` | Removes it. Its events go with it (D14). Can't fail, so it's `void`. |
| `logCare(Plant plant, String type, String dayText, String note)` → `String` | Checks type, day (1..today), and note, then calls `plant.addCareEvent`. |
| `deleteCareEvent(Plant plant, CareEvent event)` | Removes that exact object (D13). |
| `findRoomByName(String)`, `findPlantByName(String)` → object or `null` | **Only** for the loader and duplicate checks (D16). `null` means "not found". |
| `search(String text, Room roomFilter, String statusFilter)` → `ArrayList<Plant>` | "Contains", ignoring capitals. A `null` room or `""` status means "any". All three filters apply at once. |
| `countByStatus(String status)`, `countPlantsInRoom(Room room)`, `countEventsByType(String type)` → `int` | Summary counts, each one loop (no double-counting). |
| `getMostOverduePlant()` → `Plant` or `null` | Max loop with `>` (first one wins a tie, D11). `null` → "No plants overdue". |
| `public static isWholeNumber(String text)` → `boolean` | Not empty, ≤ 9 characters, all digits (D21). |
| *private helpers:* `sameName(a, b)`, `checkName(name)`, `checkRoomName(name)`, `checkWholeNumber(text, label)` | Trim + lowercase compare; blank/`\|` check; `checkRoomName` = `checkName` plus "not `ANY_ROOM`" (D30, used by `addRoom`/`renameRoom`); number check with a message (`checkWholeNumber` **trims** the text, calls the strict `isWholeNumber`, and requires ≥ 1, D24); `checkCareDay(dayText)` (number, 1..today: used by `logCare` and `addPlant`'s last-watered box); `checkPlant(self, name, room, intervalText)` (shared by `addPlant`/`editPlant`; `self` is `null` when adding, D12). Keep each method under 30 lines. |

**CSC110 concepts shown:** `ArrayList`s of objects, for-each loops, `==` vs `.equals`, String methods (`trim`,
`toLowerCase`, `contains`, `charAt`), methods returning values, a static method, max loop, counting loops, `null`.

### `SproutFile` (file store)
**Responsibility:** Saves a Garden to `data/sprout.txt` and loads it back. While loading it uses Garden's own methods,
so a bad line is rejected by the same rules as the UI. Remembers what went wrong (D22).

| Fields (all private) | Type | Meaning |
|---|---|---|
| `path` | `String` | `"data/sprout.txt"` |
| `skippedCount` | `int` | Lines rejected on the last load |
| `loadMessage` | `String` | `""`, "No save file found…", "sprout.txt is damaged…", or "N lines were skipped… They will be removed the next time you save." |
| `damaged` | `boolean` | True if the DAY line was bad (D20) |

| Method | Purpose |
|---|---|
| `SproutFile(String path)` constructor | Remembers the path. |
| `save(Garden garden)` → `String` | Writes DAY, ROOMs, PLANTs, then each plant's EVENTs in logged order. `""` or an error message. |
| `load()` → `Garden` | Missing file → `new Garden()`. Bad DAY → `damaged = true`, `new Garden()`. Otherwise reads line by line. |
| `getSkippedCount()`, `getLoadMessage()`, `isDamaged()` | Read after `load()`. |
| *private* `loadLine(Garden g, String line)` → `boolean` | Splits one line and calls the matching Garden method. False means the line was skipped. A failed name lookup passes `null` to Garden, which rejects it ("Pick a room…"), so no rule is copied here. |
| *private* `readGarden(Scanner)`, `readDay(String line)` → `int`, `writeGarden(PrintWriter, Garden)` | Helpers that keep each method short. `readDay` returns `0` for a damaged DAY line. Blank lines are ignored, not counted. |

`// BEYOND CSC110:` file reading/writing (`Scanner(File)`, `PrintWriter`) and the `try/catch` they require stay inside
this class. **Trap:** use `line.split("\\|", -1)`. Without the `-1`, an empty note at the end of a line disappears,
and the line looks like it has the wrong number of fields.

**CSC110 concepts shown:** `Scanner` (on a file instead of the keyboard), while loop, String `split`, nested loops (plants → events).

### `Main` + UI classes (Swing; tentative until `/ui-prototype`)
- **`Main`**: creates a `SproutFile("data/sprout.txt")`, calls `load()`, opens `MainWindow(garden, file)`, then calls
  `window.showLoadMessage()` (a pop-up only if the load message isn't `""`).
- **`MainWindow`** (`// BEYOND CSC110: extends JFrame`): day label + Next Day, plant table, filters, summaries, history panel, and
  Save button. Keeps `shownPlants` (what the table is showing right now) and uses `shownPlants.get(row)` (D16).
  Skips save-on-close if `loadWasDamaged` (D20); a successful Save click sets it back to `false` (D29). The X button uses
  `DO_NOTHING_ON_CLOSE` + a `WindowAdapter` that calls `closeClicked()`. Shows any non-empty message from Garden in a pop-up.
  Delete Plant first asks "Delete Basil and its 2 care events?" (a `JOptionPane` confirm). That's UI only (D25).
  Layout, from the prototype: day bar on top, Rooms list on the left (with plant counts), plant table and filters in the middle,
  history on the right, summaries along the bottom.
  Also keeps `shownRooms` (the same idea for the Rooms list), `shownEvents` (History rows, filled by the backwards loop, D13),
  and `filterRooms` (the Room filter's rooms; item 0 is "Any room", D27). After every change it calls `refresh()`, which
  rebuilds everything from Garden (rooms → room filter → `garden.search` table → history → summary) and keeps the same
  object selected. A `rebuildingFilter` flag stops the Room filter's own refill from calling `refresh()` again.
  Search runs on Enter (D28). The Summary counts all plants, not just the filtered ones.
  Every listener has a comment naming the Garden method it calls.
- **The only `if`s allowed in UI classes (D26):** "did Garden return a message?", "was anything selected?",
  "was Cancel clicked?", "add or edit mode?", and display-only wording ("Never", "1 care event" vs "2 care events").
  Any `if` that checks the garden's data belongs in Garden.
- **`PlantDialog`** (add/edit plant) and **`CareDialog`** (log care: type dropdown from the `CareEvent` constants, Day box
  starting at today, optional note → `garden.logCare`): collect text and pass it to Garden.
  Room add/rename can be simple `JOptionPane` input boxes.
- UI classes never call model setters and never contain rules (D17).

## Where the rules live
| Rule | Class.method |
|---|---|
| Name not blank, no `\|`, unique ignoring capitals and leading/trailing spaces (plants and rooms) | `Garden.addPlant` / `editPlant` / `addRoom` / `renameRoom` via `checkName`, `sameName` |
| Editing skips itself in the duplicate check (D12) | `Garden.editPlant`, `Garden.renameRoom` |
| Duplicate plant message suggests a name (e.g. "Kitchen Pothos") | `Garden.addPlant` |
| Duplicate messages name the **existing** item ("Kitchen"), not what was typed ("kitchen ") | `Garden.addRoom` / `renameRoom` / `checkPlant` |
| Need at least one room before adding a plant | `Garden.addPlant` |
| Water interval is a whole number ≥ 1 | `Garden.addPlant` / `editPlant` via `checkWholeNumber` |
| Water interval is at most 365 days (D31) | `Garden.checkPlant` (not `checkWholeNumber`, which care days also use) |
| No room may be named "Any room" (D30) | `Garden.addRoom` / `renameRoom` via `checkRoomName` |
| Text is a whole number (no crash on "abc") | `Garden.isWholeNumber` (strict) |
| Spaces around a typed number are ignored ("7 " is OK, D24) | `Garden.checkWholeNumber` trims before `isWholeNumber` |
| A bad last-watered day adds nothing, not even the plant (D23) | `Garden.addPlant` checks the day before adding |
| Confirm before deleting a plant (D25) | `MainWindow` (UI only, not a model rule) |
| Care type is Water / Fertilize / Repot | `Garden.logCare` (constants on `CareEvent`) |
| Care day is 1..today (D5) | `Garden.logCare` |
| Note has no `\|` | `Garden.logCare` |
| Optional last-watered box creates a Water event (D6) | `Garden.addPlant` → `Garden.logCare` |
| Room with plants can't be deleted | `Garden.deleteRoom` |
| Deleting a plant deletes its history | `Garden.deletePlant` (automatic: events live in the plant, D14) |
| Day only goes forward (D10) | `Garden.nextDay` (no other method changes `today`) |
| Last watered = largest Water day (D3) | `Plant.getLastWatered` |
| Status / days overdue | `Plant.getStatus(today)`, `Plant.getDaysOverdue(today)` |
| Most overdue, first wins a tie (D11) | `Garden.getMostOverduePlant` |
| Summaries never double-count (each plant once per status, every event once by type) | `Garden.countByStatus` / `countEventsByType` |
| Room filter keeps a renamed room, falls back to "Any room" if deleted (D27) | `MainWindow.refreshRoomFilter` (UI only) |
| Bad file lines skipped and counted (D8) | `SproutFile.load` / `loadLine` (rejections come from Garden) |
| Bad DAY line → start empty, don't save over it (D20) | `SproutFile.load` + `MainWindow` close handler |

## Save file format
`data/sprout.txt`: one record per line, fields separated by `|`, first field says what the line is (D19).
Written in this order: DAY first, then all ROOMs, then all PLANTs, then all EVENTs (grouped by plant, in logged order).
Last watered, status, and days overdue are **not** saved, because they're calculated.
```
DAY|12
ROOM|Kitchen
ROOM|Bedroom
PLANT|Pothos|Kitchen|3
EVENT|Pothos|Water|10|leaves yellowing
EVENT|Pothos|Fertilize|11|
```
Loading builds a `new Garden(day)` and then, for each line: `ROOM` → `addRoom`; `PLANT` → `findRoomByName`, then
`addPlant(name, room, intervalText, "")`; `EVENT` → `findPlantByName`, then `logCare(plant, type, dayText, note)`.
Any non-empty message, a `null` lookup, a wrong field count, or an unknown first field → skip the line and add 1 to `skippedCount`.

## Tests planned (model only, 1–3 per rule)
Name rules (blank / duplicate ignoring case / rename to own name allowed) · `isWholeNumber` (`""`, `"-3"`/`"12a"`/`"99999999999"`, `"007"`) ·
care day future/zero rejected · `addPlant` with interval `"7 "` accepted (D24) · `addPlant` with last watered `"20"` on Day 12 adds no plant (D23) · last watered ignores an older log (test #10) · status Overdue/Due Today/OK and never watered ·
delete room with plants rejected · delete newest Water event recalculates status · most overdue tie ·
summaries never double-count (a plant with 3 Water events counts once per status; every event counts by type) · save → load round trip.
