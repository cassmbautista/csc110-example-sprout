# Project Plan: Sprout 🌱
<!-- Written with /project-plan on Dec 2. Rules and their "why" are in docs/decisions.md (D1–D13). -->

## Requirements → features
| Requirement (official, Dealer's Choice) | Feature(s) | Priority |
|---|---|---|
| 3+ kinds of data objects in `ArrayList`s, linked | Room ← Plant ← Care Event; one manager class owns the lists (D9) | Must |
| Add, edit, remove main data + validation | F1 Rooms, F2 Plants, F3 Care events (log + delete) | Must |
| 2+ consistency rules | Room with plants can't be deleted; deleting a plant deletes its events; last watered worked out from the log (D3); unique names (D4, D9, D12) | Must |
| Search by name + 1 filter | F6 Search + room filter + status filter | Must |
| Calculated summaries, no double-counting | F7 Status counts, plants per room, events by type, most overdue plant | Must |
| Save and reopen everything | F8 Save/load: day, rooms, plants, care events (D8) | Must |
| Demo story 3–5 min | Demo story below + F9 sample data file | Must |
| Reject bad input with clear messages | Validation in the manager class and pop-up error messages, in F1–F5 | Must |
| My own: day counter, status, notes | F4 Day counter, F5 Status, F3 notes + history panel (D7) | Must |

## Rules I decided
- **Day:** starts at Day 1. **Next Day** adds 1. It never goes back (D1, D10).
- **Status:** due day = last watered + water interval. Today > due day → **Overdue**. Equal → **Due Today**. Before → **OK**. Never watered → **Due Today**.
- **Last watered** = the largest day among the plant's Water events. It isn't stored (D3). Deleting a watering recalculates the status.
- **Days overdue** = today − due day (Overdue plants only).
- **Most overdue:** a max loop with `>`, so the first plant wins a tie. If nothing is overdue, the summary says "No plants overdue" (D11).
- **Names:** plant and room names must not be blank, must be unique ignoring capitals and extra spaces, and can't contain `|`. Edits skip the item itself in the duplicate check (D4, D9, D12).
- **Water interval:** a whole number ≥ 1. Spaces around any typed number are ignored (D24).
- **Care event:** type is Water / Fertilize / Repot. Day is from 1 to today (D5). Note is optional and can't contain `|`.
- **Add Plant:** needs at least one room. The optional "last watered on day ___" box creates a Water event (D6).
- **Delete room:** rejected while it has plants ("Kitchen still has 2 plants. Move or delete them first."). **Delete plant:** asks to confirm first, then its care events are deleted too (D25).
- **Add Plant with a bad last-watered day:** nothing is added (D23).
- **Search:** "contains", ignoring capitals. Search, room filter, and status filter all apply at once.
- **History panel:** the most recently logged event is on top (a backwards loop), with columns Day | Type | Note (D13).
- **Save:** a Save button, plus a save on close. A missing file → start empty on Day 1. Bad lines are skipped, and the user is told how many (D8).

## Features by priority
### Must (needed for requirements)
- [x] **F1 Rooms:** add, rename, delete (blocked if it has plants)
- [x] **F2 Plants:** add (with the optional last-watered box), edit name/room/interval, delete (also deletes its care events)
- [x] **F3 Care events:** log Water/Fertilize/Repot with a day and an optional note; delete one; **history panel** for the selected plant
- [x] **F4 Day counter:** "Today is Day N" plus a Next Day button
- [x] **F5 Status:** Overdue / Due Today / OK column in the plant table
- [x] **F6 Search + filters:** name search, room filter, status filter
- [x] **F7 Summaries:** count per status, plants per room, events by type, most overdue plant + days overdue
- [x] **F8 Save/load:** `data/sprout.txt`, `|`-separated, Save button + save on close, bad lines skipped and counted
- [x] **F9 Sample data file** designed for the demo story

### Should (makes it good)
- [ ] Edit a care event (change its type, day, or note). Until then, delete and re-log covers mistakes.
- [ ] "Unsaved changes" reminder in the title bar

### Could (stretch)
- [ ] Row colors: red for Overdue, yellow for Due Today

## Build order
The deliverable was due Nov 30, and this plan was written Dec 2. Feature freeze is **Mon Dec 7**, which leaves 5 build days.
Models and rules come first (tested), then UI, then save/load. Every step ends with `/checkpoint`.

| When | Build | Done? |
|---|---|---|
| Wed Dec 2 | Plan (this doc), `/class-design`, quick `/ui-prototype` → tag `plan-design-prototype` | ☐ |
| Thu Dec 3 | **Model:** Room, Plant, CareEvent, manager class: add/edit/delete, all validation, status, last watered, day counter. Tests for the rules. *(Done Dec 2: also search + summaries; 17 model tests green.)* | ☑ |
| Fri Dec 4 | **UI 1:** main window: day counter + Next Day, plant table with Status, add/edit/delete rooms and plants, error pop-ups *(Done Dec 2: MainWindow + PlantDialog; sample data hard-coded in Main until F8.)* | ☑ |
| Sat Dec 5 | **UI 2:** log care + history panel + delete care event; search + room/status filters *(Done Dec 2: CareDialog, History, filters, and also the Summary bar from Sun Dec 6; no-double-count test added.)* | ☑ |
| Sun Dec 6 | ~~**Summaries** (incl. most overdue)~~ *(done early in UI 2)* + **save/load** + sample data file. Save/load round-trip test. *(Done Dec 2: SproutFile, Save button + save on close, `data/sprout.txt`; 3 SproutFileTest tests.)* | ☑ |
| Mon Dec 7 | **Feature freeze.** Fresh-download test (`git clone` into a new folder → `bash run.sh`). Should items only if everything works. | ☐ |
| Tue Dec 8 | Bug fixes, `/final-writeup` (concept map + write-up), `/demo-prep` slides, demo practice ×2 | ☐ |
| Wed Dec 9 | Final push + tag `final` **before class**, then demo | ☐ |

## Risks
| Risk | What I'll do about it |
|---|---|
| Late start, so only 5 build days | Keep the Must list fixed. Should/Could items wait until Dec 7. One feature per chat, with `/checkpoint` after each. |
| Save/load is new to me (my biggest worry) | Build it on Dec 6, after the model is solid. Write a round-trip test (save → load → same data). The loader reuses the manager's add methods, so I only have to understand the rules once. |
| Swing is new | Claude writes the Swing code marked `// BEYOND CSC110:`. I run the app after every step and report what I see. |
| Can't explain my code in Q&A | `/explain-it` after each feature. Write down the "why" in decisions.md as I go. Practice D3, D9, D11 out loud. |
| Running out of Claude usage (Pro plan) | `/clear` after every checkpoint. Start each chat from `docs/03-class-design.md`, not the whole repo. |
| Works on my laptop, not from a fresh download | Fresh-clone test on Dec 7. The sample file is committed in `data/`. |
| History is shown backwards, so the wrong event could get deleted | Delete passes the selected `CareEvent` object, not a row number (D13). Covered by test #11. |

## Manual test checklist
Start from the sample data file (Day 12) unless the test says otherwise. These double as demo steps.

| # | Do this | Expect this | Pass? |
|---|---|---|---|
| 1 | Launch with `bash run.sh` | Sample data loads: Day 12, 3 rooms, ~6 plants, at least one Overdue; summaries filled in | ✅ |
| 2 | Add room "kitchen " | Rejected: a room with that name already exists | ✅ |
| 3 | Add plant "Monstera" in Kitchen, interval 7, last watered day 12 | Appears with status OK; OK count +1; Kitchen count +1 | ✅ |
| 4 | Add plant "pothos " | Rejected: duplicate name, with a suggestion like "Kitchen Pothos" | ✅ |
| 5 | Add a plant with interval 0, a blank name, or a name with `\|`; then "Ivy" with last watered 20; then interval "7 " | Each of the first four rejected with a clear message, and Ivy is **not** added; "7 " is accepted | ✅ |
| 6 | Edit "Pothos" → "POTHOS"; then change its room | Both allowed; history stays attached; room counts update | ✅ |
| 7 | Search "pot", then filter Kitchen, then filter Overdue | Only plants matching all three show | ✅ |
| 8 | Select an Overdue plant, log Water on today's day, note "leaves yellowing" | Status → OK; the note is at the top of the history; Overdue count −1; most overdue updates | ✅ |
| 9 | Log care on Day 20 (today 12), then on Day 0 | Both rejected: "You can't log care for a future day (today is Day 12)" / day must be 1 or more | ✅ |
| 10 | Log Water on Day 2 for a plant last watered Day 10 | Accepted, but last watered stays Day 10 | ✅ |
| 11 | Delete a plant's newest Water event from its history | That event is removed (not a different one); status recalculates from the previous watering | ✅ |
| 12 | Delete Kitchen while it has plants | Rejected: "Kitchen still has plants" | ✅ |
| 13 | Delete a plant (Cancel first, then OK) | Asks "Delete Basil and its 2 care events?"; Cancel keeps it; OK removes the plant and its history; status and events-by-type counts drop | ✅ |
| 14 | Click Next Day ×3 | Day 15; the Monstera from #3 is still OK; plants past their due day turn Overdue; most overdue + days overdue update | ✅ |
| 15 | Two plants tied for most overdue | The one listed first is shown | ✅ (prototype + JUnit) |
| 16 | Save → close → reopen | Same day, rooms, plants, history (same order), summaries | ✅ |
| 17 | Close without clicking Save, then reopen | Changes are still there (save on close) | ✅ |
| 18 | Rename `data/sprout.txt`, then launch | App starts empty on Day 1 with a message, no crash | ✅ |
| 19 | Hand-edit the file: add a care event line for "Ghost Fern" | On load: "1 line was skipped"; everything else loads | ✅ |

## Demo story (3–5 min)
1. Open the app → sample data (Day 12) → point at the summaries.
2. Search "pot" → filter Kitchen → filter Overdue.
3. Add "Monstera" to the Kitchen (last watered day 12) → try "pothos " → duplicate error.
4. Select an Overdue plant → log Water with the note "leaves yellowing" → it turns OK, the note shows in the history, and the summaries + most overdue update.
5. Log care on Day 20 → error. Delete the Kitchen → "still has plants".
6. Next Day ×3 → plants go Overdue.
7. Delete a plant → its history is gone, and the counts drop. Save → close → reopen → everything back, still Day 15.
