# Project Proposal

**Name:** Example Student (instructor example)
**Project:** Dealer's Choice
**App name:** Sprout
**Repo link:** https://github.com/cassmbautista/csc110-example-sprout/tree/main/sprout-steered

## My idea in two sentences
Sprout is a plant care tracker for someone with a lot of houseplants who keeps forgetting which ones need water.
You add your houseplants grouped by room (Kitchen, Bedroom...), log care like watering, fertilizing, and repotting,
and it tells you what's overdue or due today.

## My twist / theme
Instead of real dates, Sprout has a **"Today is Day N"** counter with a **Next Day** button, so it's easy to demo:
I can make a plant go overdue in a couple of clicks instead of waiting a week. Each plant has one number,
"water every N days", and gets one status (Overdue / Due Today / OK). Fertilizing and repotting are just history,
so the status column always means one thing.

## Requirements checklist
Dealer's Choice minimum bar (from `docs/reference/project-ideas.md`):
- [ ] 3+ kinds of data objects in `ArrayList`s, linked to each other (Room, Plant, Care Event)
- [ ] Add, edit, remove for main data, with validation (bad or duplicate input rejected with clear messages)
- [ ] 2+ consistency rules that stay true when data changes
- [ ] Search by name + at least one filter
- [ ] Calculated summaries that update and never double-count
- [ ] Save and reopen everything exactly as it was
- [ ] A demo story I can show in 3–5 minutes

Every project must also:
- [ ] Store data in classes/objects and `ArrayList`s
- [ ] Keep data consistent when things change
- [ ] Reject bad input with clear messages
- [ ] Support search/filter
- [ ] Show calculated summaries
- [ ] Save and reopen everything

My own Must features:
- [ ] "Today is Day N" counter with a Next Day button (saved with the data)
- [ ] Each plant has a water interval; status is Overdue / Due Today / OK
- [ ] Log watering, fertilizing, and repotting, each with an optional note ("leaves yellowing")
- [ ] Ship a sample data file in `data/` so my instructor can test

## Rules: what happens when...
- **I log care for a future day** (Day 20 when today is Day 15): rejected with "You can't log care for a future day
  (today is Day 15)." Day 0 or negative days are rejected too.
- **I log a watering for an earlier day** (Day 2, but last watered Day 10): allowed, because I might be catching up on
  history. "Last watered" doesn't go backwards. It's always the **largest** watering day in the plant's log,
  worked out from the log instead of stored separately, so it can't disagree with the history.
- **I rename a plant:** its history stays with it. Care events point to the plant itself, not to a copy of its name.
- **Two plants have the same name** (two "Pothos"): rejected. Names must be unique across the whole app, ignoring
  capitals and extra spaces ("pothos " = "Pothos"). The message suggests something like "Kitchen Pothos".
- **I add a plant I just watered:** the Add Plant form has an optional **"Last watered on day ___"** box. If I fill it
  in, Sprout creates a Water care event for that day, using the same rules as any care event (day 1 to today).
  The log is still the only place "last watered" comes from. If I leave it blank, the plant has never been watered
  and counts as **Due Today**.
- **Status:** due day = last watered + water interval. Today past the due day → Overdue; equal → Due Today; before → OK.
- **Names and notes contain `|`:** rejected, because `|` separates fields in the save file.

## The 60-second demo I imagine
Add a Monstera to the Kitchen (watered today, every 7 days) → click **Next Day** a few times → the Monstera stays OK
while plants past their due day turn **Overdue** → log a watering with a note on an Overdue plant → it goes back to OK
and the summary updates → try to log care for a future day and see the error →
save, close, reopen, and everything is still there, including the day counter.

## One stretch goal (if time allows)
Color the rows: **red** for overdue, **yellow** for due today.

## My biggest worry
Saving and loading files, and being able to explain my code in the Q&A.

---

## Dealer's Choice only
- **Data objects (at least 3) and how they link:** **Room** (Kitchen, Bedroom...) holds plants. **Plant** has a name,
  a room, and a water interval. **Care Event** links to one Plant and has a type (Water / Fertilize / Repot), a day, and
  an optional note. One manager class owns all the `ArrayList`s and enforces the rules.
- **Add / edit / remove + validation:** add, edit, and remove rooms, plants, and care events. Reject blank or duplicate
  names, a water interval below 1, future or non-positive days, and `|` in any text.
- **Consistency rules (at least 2):**
  1. You can't delete a room that still has plants in it.
  2. Deleting a plant also deletes its care events (no history pointing at a missing plant).
  3. "Last watered" always comes from the log, so it never goes backwards or disagrees with the history.
  4. Plant names are unique; renaming keeps the history attached.
- **Search + filter:** search plants by name; filter by room and by status (Overdue / Due Today / OK).
- **Calculated summaries:** how many plants are Overdue / Due Today / OK (each plant counted once), plants per room,
  and total care events by type.
- **What gets saved and reopened:** the current day number, rooms, plants (with room and water interval), and every
  care event (plant, type, day, note).
- **Talked with the instructor and approved?** ☐ not yet ☑ yes. My instructor said a plant tracker is an approved
  Dealer's Choice, and `project-ideas.md` lists the Plant Care Tracker as approved. (date: Nov 23)
