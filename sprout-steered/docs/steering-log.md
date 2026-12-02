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

## 2026-12-02 — UI prototype
- **Goal:** Build `docs/prototype/index.html` and fill in `docs/04-ui-prototype.md`, so I could click through my manual
  test checklist before writing any Swing.
- **What I asked for:** One main screen, and a prototype that actually **enforces Garden's rules** (duplicate names,
  future days, delete room with plants), not just a mockup.
- **How I steered / corrected Claude:**
  - **Changed two of Claude's error messages.** The delete-room message now says how many plants are left ("Kitchen
    still has 2 plants…"), because Garden already counts plants per room. The duplicate-plant suggestion uses the room
    I picked ("Bedroom Pothos"), not always Kitchen.
  - **Chose to make the most-overdue tie myself** (Pothos watered on Day 8, tied with Fern), so the sample data starts
    with one clear "most overdue" plant.
  - **Scripted my clicks in a headless browser** to take screenshots, and reported what passed and what didn't.
  - **Confirmed Claude's catch:** `addPlant` must check the last-watered day before adding the plant (D23). I checked
    that Ivy with day 20 isn't added.
  - **Trailing space in numbers:** Claude flagged before my click-through that "7 " would be rejected as "not a whole
    number". I confirmed it while clicking through and picked where the trim goes: one step earlier, in
    `checkWholeNumber`, so `isWholeNumber` stays strict and its D21 tests don't change (D24).
  - **Asked for "Delete Basil and its 2 care events?"** before deleting a plant, and worked out that it's UI only (D25).
  - **Corrected Claude's pushback on the Monstera demo.** Claude said the plan never claimed Monstera turns Overdue.
    I traced the idea to my proposal's 60-second demo and to Claude's earlier demo-story message in the plan chat, so
    we fixed the proposal instead of the plan.
  - **Caught "1 days overdue"**, and decided Edit's duplicate message doesn't need a suggested name.
  - **Re-tested round 1:** everything passed, including first-wins-the-tie.
- **What I learned:** A change method should check everything before it changes anything. Otherwise an error can
  leave a half-added plant. Cleaning up input *before* a strict check keeps the check and its tests the same. A confirm
  box is UI behavior, not a model rule, so it doesn't need a test. A mistake in one doc can come from an older doc, so
  trace where it came from.
- **Next:** `/clear`, then `/build-feature` for the model (Room, Plant, CareEvent, Garden + tests) on Dec 3.

## 2026-12-02 — Model: Room, CareEvent, Plant, Garden
- **Goal:** Build the four model classes from `docs/03-class-design.md` with the planned tests (1–3 per rule). No UI yet.
- **What I asked for:** A plan before any code. Save→load round trip waits for SproutFile. All of Garden now (search +
  summaries), plus **one** search test where name + room + status apply at once. No tests for the count loops. Tests
  pass Room/Plant objects, not names (D16).
- **How I steered / corrected Claude:**
  - **Proved a test really guards its rule.** I changed `>` to `>=` in `getMostOverduePlant` on a scratch copy and the
    tie test failed ("expected Basil but was Mint"), so the test checks D11.
  - **Caught error messages that didn't match my approved prototype** (`docs/04-ui-prototype.md`): "Add a room before
    adding a plant.", the duplicate-plant wording, the interval/day messages. The prototype is the spec, so Claude
    switched to the exact wording.
  - **Rejected code we haven't learned:** `this(1)` in Garden's constructor and `new ArrayList<Room>(rooms)`. Asked for
    the same for-each copy that `Plant.getCareEvents` uses.
  - **Simplified `getDaysOverdue`:** if the status isn't Overdue return 0, otherwise today − due day. No more repeated math.
  - **Asked why `rooms.remove(room)` but a `==` loop for events.** `remove` uses `.equals`, which is `==` by default.
    Kept the explicit loop in `removeCareEvent` on purpose, since it's the D13 line I'll show in the demo.
  - **Added one exact-message test** for the duplicate-plant error, because I'll show it live.
- **What I learned:** A test is only useful if breaking the rule makes it fail. `list.remove(obj)` compares with
  `.equals`, which is `==` unless a class writes its own. A helper can return another check's `""`/message directly.
  The prototype's messages are part of the spec.
- **Next:** `/clear`, then `/build-feature` UI 1 (main window: day counter, plant table, rooms/plants add/edit/delete,
  error pop-ups).

## 2026-12-02 — UI 1: main window, rooms, plants, PlantDialog
- **Goal:** The Swing main window matching the prototype: day label + Next Day, Rooms list with add/rename/delete, plant
  table with Status, Add/Edit/Delete Plant through `PlantDialog`, error pop-ups, and the delete-plant confirm (D25).
  History, filters, summaries, and Save left for later, with grey placeholder labels marking where they go.
- **What I asked for:** A plan first. Hard-coded sample data in `Main` for now. Placeholder labels and keeping the
  selected row after add/edit (I picked these from Claude's two questions).
- **How I steered / corrected Claude:**
  - **Asked for a comment above every Swing listener** naming the Garden method it calls, so I can trace a button click
    to the model.
  - **Set the "no rules in MainWindow" rule:** any `if` that checks data belongs in Garden. Claude listed every `if` left
    in the UI (selected? Cancel? add vs edit? Garden's message? display wording?) → D26.
  - **Tested the real app with a scratch Java driver**, because `screencapture` was blocked on my machine. It lives
    outside the project, opens the real `Main`, clicks the real buttons with `doClick`, types into the real dialogs, reads
    the pop-up text, and paints the window to a PNG. Every step in Claude's try-it list passed.
  - **Caught a message bug in the model:** adding `kitchen ` said `"kitchen" already exists` (my typing), not the real
    room's name. The plant message and the prototype both use the existing name. I asked for a Garden fix with a test:
    two tests failed first ("kitchen" vs "Kitchen"), then passed.
  - **Asked for a blank Days overdue instead of 0** (like the prototype), and a **narrower Rooms panel** because
    "Spotted Begonia" was cut off. Claude stacked the room buttons so they fit at 210 px. I re-ran the driver and all
    of it looked right. 20/20 tests.
- **What I learned:** `refresh()` keeps the selection by remembering the Plant *object* and finding it again with `==`,
  so renaming or moving it doesn't lose it. `trim()` only removes spaces at the ends and `toUpperCase()` would invent a
  wrong name. The real name only exists in the Room object, so the message has to get it from there.
- **Next:** `/clear`, then `/build-feature` UI 2 (log care + history panel + delete event; search + room/status filters).

## 2026-12-02 — UI 2: History, Log Care, filters, Summary
- **Goal:** Replace UI 1's placeholders: History panel for the selected plant (newest logged on top, D13), Log Care with a
  new `CareDialog` (day starts at today), Delete Event by object, Search + Room + Status filters through `Garden.search`,
  and the Summary bar (status counts, events by type, most overdue + "1 day"/"2 days"). Garden already had the methods.
- **What I asked for:** A plan first. Same rules as UI 1: a comment on every listener naming its Garden method, and no
  data rules in the UI. Everything stays in `MainWindow` with section headers (not a separate HistoryPanel). A plant
  hidden by a filter clears the History.
- **How I steered / corrected Claude:**
  - **Redirected the one new test to the real requirement:** summaries must never double-count. The test checks that a
    plant with three Water events counts once in `countByStatus`, while `countEventsByType` counts every event. Claude
    proved it can fail by briefly making `countByStatus` count per event (`expected <1> but was <4>`), then restored it.
  - **Asked two room-filter edge cases before accepting the design:** (a) rename the filtered room, (b) delete it. The
    answer became D27: the filter remembers the Room *object*, so a rename keeps it and a delete falls back to "Any room".
  - **Tested the real app with the same scratch click-driver** as UI 1. Everything on Claude's try-it list passed, plus
    an extra check of my own: logging an older Water (Day 9) kept Basil's last watered at Day 11. Deleting the top history
    row deleted the newest event, "po" + Kitchen + Overdue showed only Pothos, Kitchen→Galley kept the filter, deleting
    an empty Porch fell back to Any room, and Next Day moved most overdue 2 → 3 → 5 days.
  - **Found a layout bug myself in the painted screenshot:** the Status dropdown was missing at the default window size
    (the one-row FlowLayout wrapped it out of sight). Claude split the filters into two rows. I re-ran it and it shows.
  - **Asked for a simpler explanation of the `rebuildingFilter` flag** and whether a no-flag way exists. The only one
    was a Filter button, so I kept the flag ("do not disturb" sign) because instant filtering is better for the demo.
  - Accepted search-on-Enter instead of live typing (D28).
- **What I learned:** The History is filled backwards, so row 0 is the *last* event in the list. Deleting by row number
  would delete the oldest event instead of the newest, and `shownEvents` turns the row back into the real object. A test
  only proves something if breaking the code makes it fail. Tests also can't see the screen: the missing dropdown only
  showed up in the painted window. 21/21 tests.
- **Next:** `/clear`, then `/build-feature` F8 save/load (`SproutFile`, Save button + save on close, round-trip test) and
  F9 sample data file.

## 2026-12-02 — F8 save/load + F9 sample data (SproutFile)
- **Goal:** Save and reopen everything with `SproutFile` (`data/sprout.txt`), Save button + save on close, and ship the
  Day 12 sample data as a real file instead of `Main.buildSampleGarden()`. Save/load was my biggest worry.
- **What I asked for:** A plan first. Loader must use Garden's own add methods; `try/catch` only inside `SproutFile`,
  marked BEYOND CSC110; missing file → empty Day 1; damaged DAY → empty AND no save on close (D20); bad lines skipped and
  counted. Three tests: round trip, one skipped bad line, one damaged DAY line. I wanted to understand every line.
- **How I steered / corrected Claude:**
  - **Made the tests use their own file:** a round trip saving to `data/sprout.txt` would overwrite my sample data on
    every `bash test.sh`. Claude switched to JUnit's `@TempDir` (a fresh folder per test, deleted afterwards).
  - **Asked two questions before any code was written:** (a) what happens to a PLANT line in a missing room, and
    (b) do EVENT lines keep the old name after a rename. While building, Claude found that Garden already rejects a
    `null` room/plant, so `loadLine` has no null check of its own; same result, the rule stays in Garden.
  - **Tested (b) myself instead of just taking the answer:** renamed Pothos → Golden Pothos, closed, and all 3 EVENT
    lines said Golden Pothos, because save rewrites the file from the objects.
  - **Tested the real app in a scratch COPY of the project** with my click-driver, so `data/sprout.txt` stayed safe:
    sample loads with no pop-up (0 skipped), Day 12, 7 plants; Next Day + Save → `DAY|13`; Next Day + close with X →
    `DAY|14`; a Ghost Fern line → "1 line was skipped"; `DAY|x` → "damaged, starting fresh", Day 1, and the file still
    said `DAY|x` after closing; missing file → "No save file found".
  - **Noticed a silent data loss and asked for a warning:** after a skip, the next save drops that line forever. The
    message now ends "…will be removed the next time you save." (test updated first, shown failing, then fixed).
  - Accepted Claude's defaults (blank lines ignored, a failed save-on-close still closes) and approved D29 (a
    successful Save click turns save-on-close back on after a damaged load).
- **What I learned:** DAY is read before the loop because the Garden must be built with the real day before any event
  is checked; otherwise every event after Day 1 is a "future day". One bad PLANT line also skips all its EVENT lines
  (1 + 2 = "3 lines were skipped"). `split("\\|", -1)` keeps an empty note. Save writes from the objects, not the old
  file. 24/24 tests.
- **Next:** `/clear`, then the Dec 7 fresh-clone test (`git clone` into a new folder → `bash run.sh`), then Should items.

## 2026-12-02 — Bad-input bugs: "Any room" room name, huge water interval (D30, D31)
- **Goal:** Fix two bugs I found by trying bad input on purpose.
- **What I asked for:** Explain first, then fix with one test each. I asked whether "Any room" is a Garden rule or a UI
  thing, and suggested a max water interval of 365.
- **How I steered / corrected Claude:**
  - **Found both bugs myself:** a room named "Any room" showed up twice in the Room filter, and an interval of
    999999999 was accepted.
  - **Picked the limit:** 365 days max, with 365 itself allowed.
  - **About the tests:** I did NOT write the two regression tests (`roomCannotBeNamedAnyRoom`,
    `intervalOver365IsRejected`). My previous chat with Claude was cut off by the usage limit right after I asked about
    these bugs. That session wrote the tests (and mentioned D30/D31) but never got to the fix or the decisions. This
    session found them uncommitted, ran them to show they failed, reused them, and added D30/D31.
  - **Checked it in the real app** with my click script: adding "any room" and renaming Kitchen to "Any Room" are both
    blocked, the filter shows only one "Any room", 999999999 and 366 are rejected, and 365 is accepted.
- **What I learned:** The "Any room" label comes from the UI, but the rule goes in Garden. Every name passes through
  `addRoom`/`renameRoom` (and loading uses them too), and the rule can be tested there. The text is now one constant,
  `Garden.ANY_ROOM`, so the label and the rule can't drift apart. The 365 max goes in `checkPlant` and not in
  `checkWholeNumber`, because `checkWholeNumber` is also used for the care day, and days can go way past 365. 26/26 tests.
- **Next:** `/clear`, then the Dec 7 fresh-clone test, then Should items.

## 2026-12-02 — Final write-up, concept map, README
- **Goal:** Fill `docs/concept-map.md`, draft `docs/final-writeup.md` and `README.md`, and run the final checks.
- **What I asked for:** Claude drafts only the factual parts. I write sections 8–10 and my concept-map top 3, and Claude
  only fixes grammar. Steering focuses on 3 moments: objects not names (D16), last watered calculated from the log (D3),
  and rejecting `this(1)` / `new ArrayList<Room>(rooms)`. The write-up says honestly how I checked the GUI:
  `screencapture` didn't work, so my scratch Java program outside the project clicks the real buttons and paints the
  window to a PNG (that's how `app-main.png` was made).
- **How I steered / corrected Claude:**
  - **Wrote my own reflections and top 3** (references, the for-each max loop in `getLastWatered`, encapsulation).
    Claude found no grammar to change and filled section 7 from my picks.
  - **In Moment B, I said who did what:** D3 was Claude's answer to my "older watering" question, and D6 (the
    last-watered box) was my catch.
  - **Corrected Claude's "not confirmed" checklist rows:** I had clicked #3, 4, 6, 8, 9, 12 and 13 in the real app during
    UI 1, UI 2 and the bug fix (Monstera add, dup pothos, interval 0, Ivy Day 20, rename to own name, care with a note,
    Day 99, delete room with plants, Delete Basil Cancel then OK). The tie (#15) was only in the prototype, so it's
    marked "prototype + JUnit".
  - **Told Claude to skip GitHub:** the repo stays local and my instructor publishes it later.
  - Claude caught design-doc drift (D30/D31 were missing) and updated it. Its replace-all accidentally ticked
    build-order rows, and it put them back.
- **What I learned:** In a max loop, `>` means a tie doesn't replace the current best, so the first plant found stays.
- **Next:** `/clear`, then `/demo-prep`. Fresh-clone test. Tag `final` once the slides PDF is in `docs/`.

## 2026-12-02 — Demo prep (demo script, slides content, practice Q&A)
- **Goal:** Get ready for the Dec 9 presentation: a timed demo script (`docs/demo-script.md`) and slide-by-slide content
  (`docs/slides-content.md`) with repo links, then practice Q&A.
- **What I asked for:** `/demo-prep`, with links built from the new repo address my instructor will publish:
  `https://github.com/cassmbautista/csc110-example-sprout/tree/main/sprout-steered`.
- **How I steered / corrected Claude:**
  - **Gave Claude the new repo link** and had it fix the old `csc110-example-sprout-steered` link in the proposal and
    the write-up, so every doc points to the same place.
  - **Asked Claude to double-check the slide links.** All 14 were fine, nothing broken. I also checked a couple myself
    against the code.
  - **Did 2 practice Q&A questions** and scored 4/5 and 5/5.
- **What I learned:** The 4/5 was "why is Room a class and not a String?" I said empty rooms would disappear with
  Strings, but that's not really true, because Garden could keep a list of name Strings. The real problem is that every
  plant would hold its own copy of the room name, and a rename would mean keeping all of them in sync by hand (D9).
- **Next:** Export the slides PDF from `docs/slides-content.md` into `docs/` (not done yet, so the `final` tag doesn't
  include it). Fresh-clone test (`git clone` into a new folder → `bash run.sh`). Present on Dec 9.
