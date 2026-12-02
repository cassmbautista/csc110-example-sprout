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
