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
