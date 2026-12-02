# Glossary
<!-- Your project's own words, agreed once so you and Claude mean the same thing. Claude adds terms
during /grill-me. Format:

**Term**: one or two sentences saying what it IS.
_Avoid_: other words that mean the same thing (so we always use one name).
-->

**Day**: A whole number (1, 2, 3...) standing in for a date. "Today" is the current day, moved forward with Next Day.
_Avoid_: date.

**Room**: A place in the house that holds plants, like Kitchen or Bedroom.
_Avoid_: location, area.

**Plant**: One houseplant with a unique name, a room, and a water interval.
_Avoid_: item.

**Care Event**: One logged act of care for one plant: a type (Water, Fertilize, Repot), a day, and an optional note.
_Avoid_: log entry, task, record.

**Water Interval**: How many days a plant can go between waterings ("water every 3 days").
_Avoid_: frequency, schedule.

**Last Watered**: The largest day among a plant's Water care events. It's worked out from the log, not stored.

**Status**: A plant's watering state: **Overdue** (today is after the due day), **Due Today**, or **OK**.
Due day = last watered + water interval. A never-watered plant is Due Today. (Filling in the optional
"last watered on day ___" box when adding a plant creates a Water care event, so it isn't never-watered.)
_Avoid_: state, alert.

**Days Overdue**: For an Overdue plant, today minus its due day. Only Overdue plants have it.
_Avoid_: lateness.

**Most Overdue Plant**: The plant with the largest days overdue, shown in the summary. If no plant is overdue, the
summary says so.

**Garden**: The manager class. It owns the list of rooms, the list of plants, and today's day, and it checks every rule.
The UI asks Garden to do things; it never changes a plant or room directly.
_Avoid_: manager, collection, home.
