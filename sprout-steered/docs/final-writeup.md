# Final Write-up
**Project:** Sprout 🌱 (Dealer's Choice) · *Instructor example*

## My app
Sprout is for someone with lots of houseplants who keeps forgetting which ones need water. Plants are grouped by room, and each one shows Overdue, Due Today, or OK. A "Today is Day N" counter with a Next Day button makes time easy to show.

## How I built it
- **Pass the object, not a name.** I wanted the history newest-first, and Claude warned that row 0 on screen would then be the wrong event. I made it a rule everywhere: the window hands Garden the thing you clicked. Deleting the top history row removed the right event.
- **No stored "last watered."** I asked what happens if I log an older watering. Claude suggested calculating it from the log. Then I noticed new plants would all say "Due Today," so I added an optional "last watered" box that creates a real watering.
- **Code I couldn't explain.** Claude used `this(1)` and `new ArrayList<Room>(rooms)`. We never learned those, so I asked for a plain loop instead.

## Connecting it to class
- **Classes and objects:** `Garden` keeps the rooms and plants. Each `Plant` points to a `Room` and holds its own list of `CareEvent`s. Because plants share the same `Room` object, renaming a room changes all of them.
- **Encapsulation:** fields are `private`, and `getRooms()` hands out a copy of the list, so changes have to go through `Garden`, which checks the rules.
- **Loops:** `getLastWatered()` is the find-the-biggest loop from class.

## What I learned
References finally clicked. The save file has to use names, because you can't write an object into a text file. Names are for the file, objects are for the running program. I also learned that if I can't explain Claude's code, I should ask before accepting it.

## What's next
I'd add editing a care event, so a wrong day doesn't mean deleting and logging it again.
