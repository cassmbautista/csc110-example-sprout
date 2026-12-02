# Decisions
<!-- Claude adds entries during /grill-me and planning. Only the "why did you do it that way?" decisions.
Newest at the bottom. Template:

## D<number>: <short title>
**Decided:** what we chose.
**Why:** the reason, in 1-2 sentences.
**Other options:** what we didn't pick (optional).
-->

## D1: A day counter instead of real dates
**Decided:** The app has a "Today is Day N" whole number and a Next Day button. Care events are logged by day number.
**Why:** It's easy to demo (a plant can go overdue in two clicks), and it avoids Java date classes we haven't learned.
**Other options:** Real calendar dates (`LocalDate`).

## D2: Only watering has an interval
**Decided:** Each plant has one "water every N days" interval. Fertilizing and repotting are logged as history only.
**Why:** (Student's call.) If fertilizing had its own interval, a plant could be overdue for fertilizer but fine on
water, and the status column would need two statuses per plant. One interval means one clear status.
**Other options:** Separate intervals for water and fertilize (Claude's first suggestion).

## D3: "Last watered" is worked out from the log, not stored
**Decided:** A plant's last-watered day is the largest day among its watering events.
**Why:** Logging an old watering (Day 2 after Day 10) can't make it go backwards, and it can never disagree with
the history.
**Other options:** A stored `lastWatered` field updated on every log.

## D4: Plant names are unique across the whole app
**Decided:** Duplicate names are rejected, ignoring capitals and extra spaces. This applies app-wide, not per room.
**Why:** Search and the save file find plants by name, so two "Pothos" would be ambiguous.
**Other options:** Unique per room only; hidden ID numbers.

## D5: No care logged for future days
**Decided:** A care event's day must be from 1 to today. Earlier days are allowed (catching up on history).
**Why:** You can't have watered a plant on a day that hasn't happened yet.

## D6: Optional "last watered on day ___" when adding a plant
**Decided:** The Add Plant form has an optional box. If it's filled in, Sprout creates a normal Water care event for
that day (same rules as D5). If it's blank, the plant has never been watered and is Due Today.
**Why:** (Student's idea.) Adding 10 plants I just watered shouldn't make all 10 show Due Today. Creating a real care
event keeps the log as the only source of truth for "last watered" (D3).
**Other options:** A stored `lastWatered` field on Plant (breaks D3); treating never-watered plants as OK (hides
plants that really need water).

## D7: Plant history panel is a Must; editing care events is a Should
**Decided:** Showing a plant's care events (type, day, note) is a Must feature. Editing a care event is only a Should.
Deleting a care event is a Must, and it's how mistakes get fixed ("delete and re-log").
**Why:** (Student's call.) Notes are a Must feature, and the demo is "log a watering with a note and see it", so the
history has to be visible. Because last watered is worked out from the log (D3), deleting a watering just recalculates
the status (back to the previous watering, or Due Today if none are left).
**Other options:** History panel as a Should (Claude's first suggestion).

## D8: Save button plus save on close; the loader skips bad lines
**Decided:** There's a Save button, and Sprout also saves when the window closes. If `data/sprout.txt` is missing, the
app starts empty on Day 1 and shows a message. While loading, any line that breaks a rule is skipped and counted, and
the user sees "N lines were skipped". That includes a line with the wrong fields, a care event for a plant that isn't
in the file, a plant in a missing room, a duplicate name, and a care event day after the saved today.
**Why:** A fresh download must never crash, and a hand-edited file shouldn't be able to sneak in data the app itself
would reject. (Student added the missing-plant case.) The loader uses the same add methods as the UI, so the rules
are checked in one place.
**Other options:** Auto-save after every change; refuse to start on a bad file.

## D9: Room is its own class, not a String
**Decided:** `Room` is a class (just a name for now). Each Plant points to its Room object. Room names are unique like
plant names (ignoring capitals and extra spaces) and can be renamed. You need at least one room before adding a plant.
**Why:** (Student asked "is it worth it?") With a String, renaming "Kitchen" means updating every plant's copy, and
if one is missed that plant ends up in a room that doesn't exist. With an object there's one name in one place, so
a rename can't miss anything. It also keeps the empty rooms in a list, and it's one of the 3 required linked data
classes (Room ← Plant ← Care Event).
**Other options:** `ArrayList<String>` of room names, with each plant storing a room-name String.

## D10: The day counter only moves forward
**Decided:** Starts at Day 1. Next Day adds 1. There's no Previous Day button.
**Why:** Going back would leave care events on "future" days, which breaks D5.

## D11: Most overdue plant: first one wins a tie
**Decided:** A find-the-max loop over the plants. It replaces the current best only when a plant is *strictly* more
overdue (`>`), so in a tie the plant that comes first in the list wins. If no plant is overdue, the summary says so.
**Why:** It's the standard max loop from class. Using `>=` would make the *last* tied plant win instead. Either works,
but `>` is the one we picked and can explain.
**Other options:** Show all tied plants.

## D12: Editing skips the item being edited in the duplicate check
**Decided:** Editing a plant or room uses the same rules as adding, but the duplicate-name check ignores the item
itself. Renaming "pothos" to "Pothos" is allowed.
**Why:** Otherwise the check would find the plant's own old name and reject a simple capitalization fix.

## D13: History shows the most recently logged event first
**Decided:** The history panel loops backwards over the plant's care events (`for (int i = size - 1; i >= 0; i--)`),
so the newest *logged* event is on top. It isn't sorted by day. The Day column shows the actual day.
**Why:** (Student's idea.) The event you just logged is the one you want to see, and no sort code is needed.
Deleting from the history removes the selected `CareEvent` object, not a row number, so the reversed order can't
delete the wrong event.
**Other options:** Logged order (oldest first); sorted by day (needs a sort).

## D14: Care events live inside their Plant, with no link back
**Decided:** Each `Plant` has its own `ArrayList<CareEvent>`. A `CareEvent` holds only type, day, and note. It has no
reference to its plant.
**Why:** A plant's history goes wherever the plant goes, so deleting a plant deletes its events automatically. Nothing
needs to go from event to plant: saving loops plant by plant, loading finds the plant by name first, and deleting
an event passes both objects (`deleteCareEvent(plant, event)`).
**Other options:** One big event list in the manager, with each event pointing to its plant (deletes would have to
hunt down matching events); a two-way link (two things to keep in sync).

## D15: The manager checks every rule and returns an error message
**Decided:** Every add/edit/delete/log method in the manager returns a `String`. `""` means it worked; anything else is
the message the UI shows. The UI checks with `message.isEmpty()`, never `== ""`. Valid care types are constants on
`CareEvent`, but the manager does the checking. Rooms don't keep a list of their plants. To find a room's plants,
the manager loops over all plants.
**Why:** (Student liked this because it's testable.) One place for rules and messages, and it only uses return
values. The type check matters even with a dropdown, because the loader reads hand-edited files (D8). One-way
Room links for the same reason as D3: two copies can disagree.
**Other options:** Throw exceptions (the usual professional way, but needs try/catch); return `boolean` (loses the reason).

## D16: The UI hands objects to the manager, not names or row numbers
**Decided:** After the user picks a room, plant, or care event, the UI passes that *object* to the manager, which compares
with `==` (same object). Looking things up by name happens only in search and when the loader reconnects lines.
Because the plant table can be filtered, the window keeps the list it is currently showing and uses `shownPlants.get(row)`.
**Why:** (Student's rule, an extension of D13.) Names can change and row numbers shift when filtering. The object
itself is always the right one.
**Other options:** Look up by name every time; use the row number as an index into the manager's list (wrong when filtered).

## D17: Model setters are plain; "the UI never calls them" is a written rule
**Decided:** `Plant` and `Room` setters don't check anything. `Garden` validates first, then calls them. The UI never
calls a model setter directly; it always goes through a `Garden` method.
**Why:** A `void` setter can't say why it refused, so validating there would split the rules across two classes
(breaks D15). Java can't enforce this in a default package, so it's a convention, written here and in the class
design. Removing setters entirely would mean replacing objects on every edit, which breaks D16.
**Other options:** Setters that validate what they can (blank, interval ≥ 1).

## D18: Checks live in Garden, calculations live on the object
**Decided:** Status, last watered, and days overdue are methods on `Plant` that take today as a parameter
(`getStatus(int today)`). Status constants live on `Plant`.
**Why:** (Student's reasoning.) A check can fail and needs a message, so it goes in Garden (D15). A calculation always
gives an answer and only needs the plant's own data plus today, which can be handed in as a parameter.
**Other options:** `garden.getStatus(plant)`.

## D19: One save file, each line tagged by its type
**Decided:** `data/sprout.txt`, written in this order: `DAY|n`, then `ROOM|name` lines (including empty rooms), then
`PLANT|name|room|interval`, then `EVENT|plant|type|day|note`, with events in the order they were logged. Last
watered, status, and days overdue are NOT saved. The loader reads top to bottom, so an EVENT before its PLANT, or
with a day after DAY, is skipped and counted (D8).
**Why:** (Student's list.) Empty rooms would vanish if they weren't saved. Logged order matters for the backwards
history (D13). Calculated values could disagree with the saved data (D3).
**Other options:** One file per class; saving calculated values.

## D20: A damaged DAY line means start empty, and don't save over the damaged file
**Decided:** DAY must be the first line and a whole number ≥ 1. If it isn't, the loader treats the file as damaged:
the app starts empty on Day 1 and says "sprout.txt is damaged, starting fresh." After a damaged load, save-on-close is
skipped; only clicking Save on purpose overwrites the file. (A *missing* file is different: start empty, and save on
close as normal.)
**Why:** Assuming Day 1 would quietly skip almost every event as a "future day", which is worse than a clear message.
(Claude raised the second part:) without the skip, closing the app would write an empty file over the damaged one and
erase what was left of the data.
**Other options:** Assume Day 1 and keep loading; guess the day from the events; always save on close.

## D21: Garden takes numbers as text and checks them with a loop, not try/catch
**Decided:** Garden methods take number inputs as `String` (`addPlant(name, room, "7", "")`) and check them with
`public static boolean isWholeNumber(String text)`: not empty, at most 9 characters, every character `0`–`9`. Only then
call `Integer.parseInt`. `""` → false, `"-3"` → false (days and intervals are never negative), `"007"` → true (= 7).
Tests: those three cases plus `"12a"` and `"99999999999"`.
**Why:** (Student chose a loop they can explain over try/catch.) Taking text means "must be a whole number" is a normal
Garden error message that can be tested (D15), and the loader passes file fields straight in. It's static because
the loader also needs it for the DAY line before a Garden exists. Why it's *on Garden*: honestly, convenience. It isn't
about plants. Garden and the loader both already use Garden, so it saves a file. 9 characters because the largest
`int` is 2,147,483,647 (10 digits): every 9-digit number fits, so `parseInt` can't overflow.
**Other options:** try/catch around `parseInt`; a separate small `InputCheck` class (more "pure", one more file).

## D22: SproutFile reports what happened during a load
**Decided:** `SproutFile` is an object. After `load()` returns the `Garden`, the window asks it `getSkippedCount()`,
`getLoadMessage()`, and `isDamaged()`.
**Why:** (Student's call.) Skipped lines are a fact about the file, not the garden. Garden never knows files exist.
**Other options:** Garden stores the skipped count.

## D23: addPlant checks the last-watered day before adding the plant
**Decided:** `addPlant` checks every input, including a non-blank last-watered day (1..today), before it adds anything.
Only then does it add the plant and log the Water event.
**Why:** (Found while building the UI prototype, student confirmed it.) If the plant were added first and `logCare` rejected
the day afterward, the user would see an error but still get a plant with no history. In the prototype, "Ivy" with last
watered 20 on Day 12 was correctly **not** added.
**Other options:** Add first, then remove the plant if `logCare` fails (more steps, easy to get wrong).

## D24: Garden trims typed numbers; isWholeNumber stays strict
**Decided:** `checkWholeNumber` trims the text before calling `isWholeNumber`, the same way names are trimmed. So `"7 "`
is accepted as 7. `isWholeNumber` itself still rejects anything that isn't only digits.
**Why:** (Claude flagged it; student confirmed it in the prototype and chose where the trim goes.) A trailing space was rejected as "not a whole number",
which would confuse a real user. Keeping `isWholeNumber` strict means its tests from D21 don't change.
**Other options:** Make `isWholeNumber` trim (it would hide the trim inside a check); leave it strict and confuse users.

## D25: Confirm before deleting a plant (UI only)
**Decided:** Delete Plant asks "Delete Basil and its 2 care events?" before calling `Garden.deletePlant`. Cancel does nothing.
**Why:** (Student's call after clicking through the prototype.) A delete also takes the whole history with it and can't be
undone. This is a UI step, not a rule, so `Garden.deletePlant` stays `void` and can't fail, and there's nothing to test for it.
Delete Room needs no confirm because it only works on an empty room. Delete Event deletes one row.
**Other options:** No confirm (one mis-click loses the history); an Undo button (too much for 5 build days).

## D26: UI ifs only check the screen; data checks stay in Garden
**Decided:** `MainWindow` and `PlantDialog` may only use `if` for screen things: did Garden return a message, is a row
selected, was Cancel clicked, add vs edit mode, and display wording ("Never", "1 care event"). Anything that checks the
garden's data (blank names, "is this room empty", "are there any rooms") is left to Garden, even when the UI could check it
sooner. For example, Add Plant opens even with no rooms, and Garden's "Add a room before adding a plant." pops up on OK.
Every Swing listener has a comment naming the Garden method it ends up calling.
**Why:** (Student's request when building UI 1.) Rules in Garden can be tested, and there's only one copy of each rule. The
listener comments let you trace a button click to the model during the demo.
**Other options:** Let the UI check some things early (e.g. disable Add Plant when there are no rooms). That's friendlier,
but it makes a second copy of a rule that tests can't reach.

## D27: The Room filter remembers a Room object; a deleted room falls back to "Any room"
**Decided:** `MainWindow` keeps its own `filterRooms` list for the Room filter dropdown. On every `refresh()` it reads the
picked Room *object* first, rebuilds the dropdown from `garden.getRooms()`, and re-picks that object with `==`. A renamed
room is the same object, so the filter stays on it and shows the new name ("Kitchen" → "Galley"). A deleted room isn't in
Garden's list anymore, so nothing matches and the filter goes back to "Any room". It never points at a deleted room.
**Why:** (Student's question while building UI 2.) This is D16 again: hold objects, not names or positions. Keeping the
picked room by its *name* would lose it on a rename. Keeping it by *position* would jump to the wrong room after a delete.
The list is separate from `shownRooms` because `refreshRooms()` replaces `shownRooms` before the filter is rebuilt.
**Other options:** Reset the filter to "Any room" on every change (simpler, but annoying); store the room's name (breaks on rename).

## D28: Search runs when you press Enter, not on every keystroke
**Decided:** The Search box filters when Enter is pressed (or when either dropdown changes). The prototype filtered on
every keystroke.
**Why:** Live typing in Swing needs a `DocumentListener`, which is an anonymous class with three methods. That's a lot
of beyond-CSC110 code to explain for a small gain. Enter uses the same one-line listener as the buttons.
**Other options:** Live search with a `DocumentListener` (a Could item if there's time); a separate Search button.

## D29: After a damaged load, clicking Save turns save-on-close back on
**Decided:** `MainWindow.loadWasDamaged` starts as `file.isDamaged()`. A successful Save click sets it to `false`, so
from then on closing the window saves as normal. Also: blank lines in `sprout.txt` are ignored, not counted as skipped,
and if save-on-close fails the error pops up and the app still closes.
**Why:** (Claude proposed while building F8; student agreed to the blank-line and close-failure defaults.) Once you've
saved on purpose, the damaged file is already gone, so there's nothing left to protect. A trailing empty line isn't bad
data. A window that refuses to close because the disk is read-only would be a trap.
**Other options:** Keep skipping save-on-close for the whole session; count blank lines as skipped; block closing on a failed save.
**Added (student, after testing):** the skipped-lines message ends with "It/They will be removed the next time you save.",
because saving rewrites the file from the Garden and skipped lines would otherwise disappear without warning.

## D30: No room may be named "Any room"
**Decided:** `Garden.addRoom` and `renameRoom` reject "Any room" (ignoring capitals and spaces). The text lives once in
`Garden.ANY_ROOM`, and `MainWindow` uses that same constant for the Room filter's first item.
**Why:** (Student found it testing bad input.) A room with that name showed up twice in the Room filter, and you couldn't
tell which one was the real room. It's a data rule, so it lives in Garden and has a test (D26). That also covers loading.
**Other options:** Rename the filter option to something users are unlikely to type (could still clash); check only in the UI (not testable).

## D31: Water interval is 1 to 365 days
**Decided:** `checkPlant` rejects intervals over `Garden.MAX_WATER_INTERVAL` (365), on Add and Edit. 365 itself is allowed.
**Why:** (Student found 999999999 was accepted, and suggested 365.) No houseplant goes more than a year between waterings,
and a huge number makes due-day math meaningless.
**Other options:** No limit (current bug); a smaller limit like 60 (could block real slow-water plants).
