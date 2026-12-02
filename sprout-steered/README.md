# Sprout 🌱

A houseplant care tracker: group plants by room, log watering, fertilizing, and repotting, and see at a glance which
plants are Overdue, Due Today, or OK.

![Sprout main window with the sample data on Day 12](docs/images/app-main.png)
<sub>Screenshot painted by a scratch test driver that clicks the real app (see the write-up, section 5).</sub>

## How to run
Requires Java 21 or newer.
- **Windows:** double-click `run.bat`
- **Mac / Linux:** `bash run.sh`
- **Tests:** `test.bat` or `bash test.sh` (26 JUnit tests for the model rules)

Sample data is in `data/sprout.txt` and loads automatically (Day 12, 3 rooms, 7 plants). The app saves back to that file.

## Features
- **"Today is Day N"** counter with a **Next Day** button instead of real dates, so status changes are easy to demo
- **Rooms:** add, rename, delete (a room that still has plants can't be deleted)
- **Plants:** add (with an optional "last watered on day ___"), edit, delete (asks first, and removes the plant's history too)
- **Care log:** Water / Fertilize / Repot with an optional note; History panel with the newest logged event on top; delete an event
- **Status:** each plant is Overdue / Due Today / OK, worked out from its watering log and its "water every N days" interval
- **Search + filters:** name search plus Room and Status filters, all at once
- **Summary:** counts per status, events by type, and the most overdue plant with how many days overdue
- **Save and reopen:** Save button plus save on close; bad lines in the file are skipped, counted, and reported
- **Validation:** clear messages for blank or duplicate names, bad numbers, future care days, and the `|` character

## Project documents
- [Proposal](docs/01-proposal.md) · [Plan](docs/02-project-plan.md) · [Class design](docs/03-class-design.md) · [UI prototype](docs/04-ui-prototype.md)
- [Final write-up](docs/final-writeup.md) · [Concept map](docs/concept-map.md) · [Steering log](docs/steering-log.md) · [Decisions](docs/decisions.md)

Built for CSC110 with Claude Code as a pair programmer.
