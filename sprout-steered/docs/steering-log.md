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
