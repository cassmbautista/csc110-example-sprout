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
