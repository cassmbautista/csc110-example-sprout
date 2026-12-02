# Steering Log
<!-- How YOU directed Claude. /checkpoint drafts an entry at the end of each task and asks you to correct it.
Be honest and specific. The best entries show a moment you changed Claude's direction.
You'll use these in your write-up and slides. Template:

## <date> — <task>
- **Goal:**
- **What I asked for:**
- **How I steered / corrected Claude:** (rejected an idea, caught a bug, asked for simpler code, gave an example...)
- **What I learned:**
- **Next:**
-->

## 2026-12-02 — Proposal (Sprout, Dealer's Choice)
- **Goal:** Write `docs/01-proposal.md` for Sprout, a plant care tracker (Dealer's Choice, approved by my instructor Nov 23).
- **What I asked for:** A plant tracker with plants grouped by room, care logging (water, fertilize, repot), and
  overdue/due-today status; a "Today is Day N" counter with a Next Day button instead of real dates; search/filter,
  a summary, and save/reopen.
- **How I steered / corrected Claude:**
  - **Rejected Claude's suggestion of separate water and fertilize intervals.** A plant could be overdue on fertilizer
    but fine on water, and the status column would need two statuses. I chose a water interval only, with fertilizing
    and repotting as history (D2).
  - **Moved notes on care events into the Musts.** Notes were one of the stretch-goal options Claude offered (Claude
    recommended a "Needs care today" list). I made notes a Must because they're tiny, and picked red/yellow row
    colors for overdue/due today as my stretch goal instead.
  - **Asked four "what happens when" questions:** logging care for a future day, logging an older watering, renaming
    a plant, and duplicate names. Claude's answers became rules in the proposal (D3–D5).
  - **Caught a problem with "never watered = Due Today":** adding 10 plants on Day 1 would show all of them as Due
    Today. I suggested an optional "last watered on day ___" box on Add Plant that creates a real Water care event,
    so the log stays the only source of truth (D6).
  - **Questioned D4:** if care events point to the Plant object, why does the save file use names? I'm saving that
    for class design.
- **What I learned:** Working out a value from the log (like "last watered") instead of storing it means it can't get
  out of sync. An object reference only exists while the program runs, so a text save file needs something written
  down, like a unique name or an ID, to reconnect objects when loading.
- **Next:** `/project-plan`

## 2026-12-02 — Project plan
- **Goal:** Write `docs/02-project-plan.md`: every Dealer's Choice requirement mapped to features, rules,
  Must/Should/Could, a build order for Dec 3–9 (deliverable was due Nov 30), risks, and a manual test checklist.
- **What I asked for:** A plan built from my proposal, answering Claude's two rounds of planning questions.
- **How I steered / corrected Claude:**
  - **Added a summary Claude's draft didn't have:** the most overdue plant and how many days overdue. It's a
    find-the-max loop like we did in class, so it's a good one to show. Claude's tie question led to the `>` rule (D11).
  - **Made the history panel a Must.** Claude recommended it as a Should. My demo is "log a watering with a note and
    see it", so without the panel I couldn't show the notes I made a Must. Editing care events stayed a Should,
    since deleting and re-logging covers mistakes (D7).
  - **Added a loader rule:** a care event line for a plant that isn't in the file (like after a hand-edit) gets
    skipped and counted, the same as a broken line. Claude extended that to every rule (D8).
  - **Questioned whether Room needs to be a class** if it's just a name. Claude explained: with a String, renaming
    a room means updating every plant's copy, and missing one puts a plant in a room that doesn't exist. Plus it's
    one of the 3 required linked classes. We kept Room as a class (D9).
  - **Proposed showing history newest-first with a backwards for loop** instead of writing a sort (D13). Claude
    pointed out that a reversed list means row numbers don't match list positions, so Delete must pass the
    CareEvent object, not a row number. That's now a risk and test #11.
  - Agreed with Claude that editing skips the item itself in the duplicate check (D12). I hadn't thought of a
    rename finding itself.
- **What I learned:** In a max loop, `>` keeps the first tied item and `>=` keeps the last. Because last watered is
  worked out from the log, deleting a watering fixes the status automatically. When a list is shown in a different
  order than it's stored, pass the object itself, not the row number.
- **Next:** `/class-design`, then `/ui-prototype`, then tag `plan-design-prototype`.

## 2026-12-02 — Class design (grill-me style)
- **Goal:** Write `docs/03-class-design.md`: which class owns what and why, not just a diagram.
- **What I asked for:** `/class-design` run as a grilling, so I'd understand every ownership choice. Three rounds of
  questions, then the design doc (Room, Plant, CareEvent, Garden, SproutFile, MainWindow + dialogs), D14–D22.
- **How I steered / corrected Claude:**
  - **Asked if CareEvent needs a link back to its Plant** once events live inside the plant's list. Claude checked
    save, load, summaries, and delete: nothing breaks, delete just passes both objects (D14).
  - **Asked who rejects a care type like "Mist".** Constants go on CareEvent, but Garden does the check, and it
    matters because the loader reads hand-edited files (D15).
  - **Asked if returning `""` for success is normal.** Claude said honestly it isn't the pro way (exceptions are),
    but it fits what I know. I learned to check with `isEmpty()`, never `== ""`.
  - **Made my own rule: the UI hands Garden the object, not a name or row number** (extending D13). Names are only
    looked up in search and the loader. Claude added the filtered-table case: use `shownPlants.get(row)` (D16).
  - **Asked what actually stops the UI from calling `plant.setName("")`.** Answer: nothing, it's a written
    convention (D17). Claude then made the list getters return copies, which enforces it for the lists.
  - **Explained check vs. calculation myself:** status is a calculation on Plant with today passed in, not a check
    in Garden (D18). Listed what to save and not save, including empty rooms and logged order (D19).
  - **Asked three "what happens when" file questions** (EVENT before its PLANT, event day after DAY, bad DAY line).
    I agreed starting fresh is better than silently losing history, and Claude caught that save-on-close would then
    overwrite the damaged file with an empty one. I didn't see that (D20).
  - **Chose a digit-checking loop over try/catch** and named the edge cases myself (`""` false because an empty
    loop says yes, `"-3"` false, `"007"` true). Claude added the 10-digit overflow case and the 9-character limit (D21).
  - **Pushed back on why `isWholeNumber` is on Garden.** I asked Claude to admit it's convenience rather than make up
    a deep reason. D21 now says so.
  - **Asked if the copied event list holds the same objects.** Yes, it's a shallow copy, which is why delete-by-`==` works.
- **What I learned:** Put a rule in the class that has all the information to check it. Checks that can fail go in
  the manager; calculations go on the object, with missing info passed as a parameter. One-way links can't disagree.
  A shallow copy is a new list of the same objects. Never save values you can calculate.
- **Next:** `/clear`, then `/ui-prototype`, then tag `plan-design-prototype`.
