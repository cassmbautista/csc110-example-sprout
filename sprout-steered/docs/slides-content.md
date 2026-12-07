# Slides Content
<!-- 7 slides plus a 2-slide appendix. -->

## Slide 1: Sprout 🌱
- A houseplant care tracker
- For people who forget to water

**Say:** Sprout is for someone with lots of houseplants who forgets which ones need water.

## Slide 2: Features
**Image:** `docs/images/app-main.png`
- See who needs water at a glance
- Water several plants at once
- Search and filter by room or status
- Care history for each plant
- **What's different:** a "Next Day" button, so you can watch plants go overdue

*(Then switch to the live demo.)*

## Slide 3: How I built it: pass the object
- **Claude warned:** row 0 could be the wrong event
- **I changed:** the window passes what you clicked
- **So now:** the right event is always deleted

## Slide 4: How I built it: code I could explain
- **Claude suggested:** `this(1)`, copying a list in one line
- **I changed:** asked for what we'd learned
- **So now:** a plain loop I can explain

## Slide 5: Connecting it to class
- **Objects holding objects:** each `Plant` points to a `Room`
- **Why it matters:** rename the room once, every plant updates

```java
public class Plant {
    private String name;
    private Room room;
    private int waterInterval;
    private ArrayList<CareEvent> careEvents;
```

**Say:** A plant doesn't keep its own copy of the room's name. It points to the Room object, the same one other plants
point to. That's the difference between a class and an object that finally made sense to me: `Room` is the plan, and
"Kitchen" is one object that several plants share.

## Slide 6: What I learned
- Names are for files, objects for programs
- If I can't explain it, I ask

---

## Slide 7: Questions?

---

## Appendix A1: My classes
- [`Room`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/Room.java): a place, like "Kitchen"
- [`CareEvent`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/CareEvent.java): one care: type, day, note
- [`Plant`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/Plant.java): owns its history; calculates status
- [`Garden`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/Garden.java): keeps the lists and checks every rule
- [`SproutFile`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/SproutFile.java): saves and loads the garden
- [`Main`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/Main.java): starts the app
- [`MainWindow`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/MainWindow.java): the main screen
- [`PlantDialog`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/PlantDialog.java): add or edit a plant
- [`CareDialog`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/CareDialog.java): log care
- [`HistoryDialog`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/HistoryDialog.java): one plant's care history
- [`RoomsDialog`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/RoomsDialog.java): manage rooms
- [`SproutTheme`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/SproutTheme.java): colors and style
- [`StatusCellRenderer`](https://github.com/cassmbautista/csc110-example-sprout/blob/main/sprout-steered/src/StatusCellRenderer.java): colors the status column

## Appendix A2: My data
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
