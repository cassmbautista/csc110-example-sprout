# UI Prototype
<!-- Written with /ui-prototype on Dec 2. The clickable prototype is docs/prototype/index.html (open it in a browser). -->

**Open the prototype:** `docs/prototype/index.html`. It's a throwaway HTML draft. Its JavaScript copies the Garden rules
and messages from `03-class-design.md`, so the manual test checklist can be clicked through before any Swing exists.

## Screens
One main window (→ `MainWindow`) and two small pop-up forms.

| Screen | What's on it | Requirements |
|---|---|---|
| Main: top bar | "Today is Day 12", **Next Day**, **Save** | F4 day counter, F8 save |
| Main: Rooms (left) | Room list with plant counts ("Kitchen (2)"), **Add / Rename / Delete** (input boxes → `JOptionPane`) | F1 rooms, F7 plants per room, delete-room rule |
| Main: Plants (center) | Search box, Room filter, Status filter; table Name, Room, Every N days, Last watered, Status, Days overdue; **Add / Edit / Delete Plant** | F2 plants, F5 status, F6 search + filters |
| Main: History (right) | Selected plant's events, newest on top (Day, Type, Note); **Log Care**, **Delete Event** | F3 care events + history panel (D13) |
| Main: Summary (bottom) | Overdue / Due Today / OK counts, events by type, most overdue plant + days overdue | F7 summaries |
| Plant form (→ `PlantDialog`) | Name, Room dropdown, Water every (days), optional "Last watered on day" (Add only) | F2, D6 |
| Care form (→ `CareDialog`) | Type dropdown, Day (starts at today), optional Note | F3 |

## Navigation flow
- Main → select a plant → History fills in.
- Main → [Add Plant] / [Edit Plant] → Plant form → [OK] → back to Main (table, rooms, and summary update), or an error pop-up keeps the form open.
- Main → select plant → [Log Care] → Care form → [OK] → history + status + summary update.
- Main → select plant → [Delete Plant] → "Delete Basil and its 2 care events?" → [OK] removes it / [Cancel] does nothing.
- Main → select a history row → [Delete Event] → that exact event is removed.
- Main → [Add / Rename Room] → input box → back to Main. [Delete Room] → removed, or an error pop-up.
- Main → [Next Day] → every status recalculates. [Save] → (prototype: "Saved (not really — prototype)").

## Errors and messages
All errors are pop-ups (`JOptionPane` in Swing) showing the string Garden returns (D15).
- `Name can't be blank.` / `Name can't contain the | character.`
- `A room named "Kitchen" already exists.`
- `A plant named "Pothos" already exists. Try a different name, like "Bedroom Pothos".` (uses the room picked in the form; Edit just says it already exists)
- `Water interval must be a whole number of 1 or more.` / `Day must be a whole number of 1 or more.`
- `You can't log care for a future day (today is Day 12).`
- `Note can't contain the | character.`
- `Kitchen still has 2 plants. Move or delete them first.` (`1 plant … it` for a single plant)
- `Add a room before adding a plant.`
- Confirm (not an error): `Delete Basil and its 2 care events?`
- Summary when nothing is overdue: `No plants overdue`. Days use `1 day` / `2 days`.

## Screenshots
![Prototype at start (Day 12, sample data)](images/prototype-start.png)
![Prototype after Next Day ×3 (Day 15)](images/prototype-day15.png)

## What I found clicking through
I scripted the clicks in a headless browser so I could take screenshots.

**Worked as planned:** duplicate room "kitchen ", duplicate "pothos " with Bedroom picked (got the Bedroom Pothos message),
interval 0, future day 20, day 0, pipe in a note, blank name, search "pot", Kitchen + Overdue filter, logging a water with a
note (Pothos went Overdue → OK, summary updated), logging an older Day 2 watering didn't move last watered backwards,
deleting the TOP history row deleted the newest one (so the backwards loop + delete-by-object works), delete Kitchen said
"still has 3 plants", rename pothos → POTHOS allowed, rename to "fern" rejected, Next Day ×3.

**Problems found and what changed:**
1. Claude noticed that `addPlant` would add the plant *before* checking the last-watered day. I agree: check the
   last-watered day BEFORE adding the plant. I confirmed Ivy didn't get added when the day was 20. → **D23**, class design + checklist #5 updated.
2. Claude warned me before I clicked through, and I confirmed it: typing "7 " with a trailing space gets rejected as
   "not a whole number". That would confuse a real user. Garden should
   trim the text before checking, the same way it trims names, and `isWholeNumber` itself stays strict. → **D24**, class design, plan rules, checklist #5, one new test.
3. Delete Plant deleted Basil and its history with no "are you sure?". Since a delete takes all the history with it, I
   want a confirm like "Delete Basil and its 2 care events?". UI only. → **D25**, class design (MainWindow), checklist #13.
4. The "Monstera turns Overdue after Next Day" idea came from my proposal's 60-second demo ("click Next Day a few times
   → it turns Overdue") and from Claude's demo-story message in the plan chat. But with interval 7 and watered Day 12,
   Monstera is still OK on Day 15. The plan's checklist #14 is right (the screenshot shows it). → Fixed the proposal's
   demo line to match: Monstera stays OK, and the plants past their due day turn Overdue. The plan didn't change.
5. Edit Plant's duplicate message doesn't suggest a name like Add does. Not a big deal, leave it. → No change.
6. The summary would say "1 days overdue" for a 1-day plant. Same fix as the "1 plant" room message. → Prototype fixed; the real summary uses "1 day" / "N days".

**Round 1 re-check (all passed):** Ivy with day 20 rejected and NOT added; Ivy with "7 " accepted; Delete Basil asks
"Delete Basil and its 1 care event?", Cancel keeps it, OK deletes it; watering Pothos on Day 8 made a tie with Fern at
1 day, and the summary shows "Pothos (1 day overdue)", so first-wins-the-tie works (checklist #15).
