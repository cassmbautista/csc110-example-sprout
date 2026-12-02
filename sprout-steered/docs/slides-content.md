# Slides Content
<!-- Drafted with /demo-prep on Dec 2. Build the deck in Google Slides / PowerPoint / Canva, then export docs/slides.pdf
and upload it to Canvas. Snippets are copied from the current files (commit 0ef01e6); line numbers were checked.
Links use the published repo, where this project lives in the sprout-steered/ subfolder. They will 404 until it's live. -->

**Repo base for links:** `https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/`

---

## Slide 1: Sprout 🌱: the app & the user
- Sprout: a houseplant care tracker
- For people who forget watering
- "Who needs water today?" in one glance
- Day counter makes it demo-able
- *(your name)*

**Image:** `docs/images/app-main.png` (Day 12 sample data).

**Speaker notes:** Sprout is for someone with lots of houseplants who keeps forgetting which ones need water. You group
plants by room, log watering, fertilizing, and repotting, and every plant gets a status: Overdue, Due Today, or OK.
Instead of real dates there's a "Today is Day N" counter, so I can show a plant going overdue in a few clicks. Let me show
you. *(Switch to the live demo: `docs/demo-script.md`, about 3 minutes.)*

---

## Slide 2: My classes at a glance
**Model (data + rules, no Swing):**
- [`Room`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/Room.java): a place, like "Kitchen"
- [`CareEvent`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/CareEvent.java): one care: type, day, note
- [`Plant`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/Plant.java): owns its history; calculates status
- [`Garden`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/Garden.java): the manager: lists, day, every rule

**Save/load (no Swing):**
- [`SproutFile`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/SproutFile.java): Garden ↔ `data/sprout.txt`

**UI (Swing):**
- [`Main`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/Main.java): loads the file, opens the window
- [`MainWindow`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/MainWindow.java): shows everything, passes clicks to Garden
- [`PlantDialog`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/PlantDialog.java): Add / Edit Plant form
- [`CareDialog`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/CareDialog.java): Log Care form

**Image (optional):** the Mermaid class diagram from `docs/03-class-design.md`, or two colored boxes: Model | UI.

**Speaker notes:** Garden is the boss: it owns the list of rooms, the list of plants, and today's day, and every change
goes through it so it can check the rules first. Each Plant owns its own list of care events and works out its own status.
The UI classes only show things and pass clicks to Garden, so all my rules live in classes I can test without a window.

---

## Slide 3: Steering → code: hand Garden the object, not a name (D16)
- **Claude warned:** row 0 = wrong event
- **I changed:** UI always passes the object
- **So now:** Garden compares with `==`
- **CSC110 concept:** object references, `==` vs `.equals`
- **Checked:** deleted top row in the real app

**Claude suggested → I changed:** I wanted the History newest-first using a backwards loop instead of a sort. Claude pointed
out that row 0 on screen is then the *last* item in the list, so deleting "row 0" would delete the wrong event. I turned
that into a rule for the whole app: when the user picks a room, plant, or event, the UI hands Garden that **object**.

**Snippet:** [`Plant.removeCareEvent`, Plant.java lines 64–71](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/Plant.java#L64-L71). **Key line: 66.**
```java
    public void removeCareEvent(CareEvent event) {
        for (int i = 0; i < careEvents.size(); i++) {
            if (careEvents.get(i) == event) {          // ← key line
                careEvents.remove(i);
                return;
            }
        }
    }
```
**Also link:** where the row becomes an object: [`HistoryDialog.selectedEvent`, lines 104–110](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/HistoryDialog.java#L104-L110)
(`return shownEvents.get(row);`).

**Speaker notes:** Names can change and row numbers shift when you filter or show a list backwards, but the object itself is
always the right one. So the window keeps the list it's showing, turns the clicked row back into the real CareEvent, and
`removeCareEvent` finds that exact object with `==`. I checked it in the real app: deleting the top History row removed the
newest event, and renaming Kitchen to Galley kept the room filter on it.

---

## Slide 4: Steering → code: "last watered" comes from the log (D3, D6)
- **Claude suggested:** calculate it, don't store it
- **I changed:** add "last watered" box
- **So now:** box creates a real Water event
- **CSC110 concept:** for-each loop, max loop
- **Checked:** delete newest watering → status recalculates

**Claude suggested → I changed:** I asked "what if I log a watering for an older day, does last watered go backwards?"
Claude's answer was to calculate last watered from the log instead of storing it (D3). My part: with nothing stored,
every new plant would show "Due Today", so I suggested an optional "last watered on day ___" box that creates a real Water
event (D6). The log stays the only place the answer comes from.

**Snippet:** [`Plant.getLastWatered`, Plant.java lines 74–82](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/Plant.java#L74-L82) (body shown, from line 75). **Key line: 77.**
```java
        int last = 0;
        for (CareEvent event : careEvents) {
            if (event.getType().equals(CareEvent.WATER) && event.getDay() > last) {   // ← key line
                last = event.getDay();
            }
        }
        return last;
```

**Speaker notes:** This is the find-the-max loop from class: start at 0, look at every care event, and keep the biggest
Water day. Because it's worked out every time, an older watering can't make it go backwards, and deleting a watering fixes
the status by itself. I tested that in the app (logging Water on Day 9 kept Basil at Day 11), and the JUnit test
`deletingNewestWaterEventRecalculatesStatus` checks it too.

---

## Slide 5: Steering → code: code I couldn't explain (`this(1)`, copy constructor)
- **Claude suggested:** `this(1)` and `new ArrayList<Room>(rooms)`
- **I changed:** use what we learned
- **So now:** plain for-each copy loop
- **CSC110 concept:** encapsulation, `ArrayList`, for-each
- **Checked:** all tests still pass

**Claude suggested → I changed:** When Claude wrote Garden, the constructor called `this(1)` and `getRooms()` used
`new ArrayList<Room>(rooms)`. Both worked, but we never learned either one, and I knew I'd be asked about Garden. `Plant`
already copied its events with a plain for-each loop, so I asked Garden to do it the same way.

**Snippet:** [`Garden.getRooms`, Garden.java lines 46–52](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/Garden.java#L46-L52). **Key line: 48.**
```java
    public ArrayList<Room> getRooms() {
        ArrayList<Room> copy = new ArrayList<Room>();
        for (Room room : rooms) {          // ← key line
            copy.add(room);
        }
        return copy;
    }
```
**Also link:** the two constructors that now just set their own fields: [Garden.java lines 17–32](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/Garden.java#L17-L32).

**Speaker notes:** `getRooms` hands out a new list, so the UI can read the rooms but can't add one behind Garden's back:
every change has to go through a Garden method that checks the rules. It's a shallow copy, a new list holding the same
Room objects, which is why passing an object back to Garden and comparing with `==` still works. My rule from this: if I
can't explain it, I ask before I accept it.

---

## Slide 6: My data
- Plant points to a `Room` object
- Interval and days are `int`
- Status is calculated, never saved
- Names are saved, not references
- One record per line, `|` between fields

**Key fields and why their types:**
| Class | Field | Type | Why |
|---|---|---|---|
| `Plant` | `room` | `Room` | A reference, so renaming a room reaches every plant (D9) |
| `Plant` | `waterInterval` | `int` | Whole days, 1–365, used in math (D31) |
| `Plant` | `careEvents` | `ArrayList<CareEvent>` | Each plant owns its own history (D14) |
| `CareEvent` | `type` | `String` | One of the constants `WATER`, `FERTILIZE`, `REPOT` |
| `CareEvent` | `day` | `int` | Day number, 1 to today (D5) |
| `Garden` | `today` | `int` | Only goes forward (D10) |

**Saved vs calculated:** saved = the day, rooms, plants (name, room name, interval), every care event (plant name, type,
day, note). Calculated, never saved = last watered, status, days overdue, all summaries (D3, D19).

**Real lines from `data/sprout.txt`:**
```
DAY|12
ROOM|Kitchen
PLANT|Pothos|Kitchen|3
EVENT|Pothos|Water|7|leaves droopy
EVENT|Basil|Water|11|
```

**Speaker notes:** Each line starts with what kind of record it is, then the fields, split by `|`. The file has to use
names, because you can't write a memory reference into a text file, so when it loads, `SproutFile` looks the names up and
reconnects the objects using Garden's own add methods. That means a broken line in the file gets rejected by the same rules
as the UI. Status isn't saved because it would go stale the moment you click Next Day.

---

## Slide 7 (optional): What I learned
- References: names for files, objects for programs
- A test must fail when the rule breaks
- If I can't explain it, ask

**Speaker notes:** Use your own words from section 9 of `docs/final-writeup.md`.

---

## How I checked the GUI (honest note, say it on slide 3 or in Q&A)
Claude can't see or click the app, and `screencapture` didn't work on my Mac. So I wrote a small scratch Java program
**outside the project** that starts the real `Main`, clicks the real buttons with `doClick()`, types into the real dialogs,
reads the pop-up messages, and paints the window to a PNG. Everything I say "worked in the app" came from that, including
the screenshot on slide 1, and it's how I found the missing Status dropdown and the lowercase room-name message. It isn't
in the repo, so my instructor can't rerun it, but every check can be done by hand with `bash run.sh`.
