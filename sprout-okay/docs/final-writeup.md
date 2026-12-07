# Final Write-up
**Project:** Sprout 🌱 (Dealer's Choice) · *Instructor example*

## My app
Sprout is for people with lots of houseplants. You log watering and other care, and it shows which plants are overdue or due today.

## How I built it
- Claude kept all care events in one list matched by plant name. I asked what happens on rename, and we moved the history into each `Plant`.
- Logging an old watering moved "last watered" backward, so we added a rule that it only moves forward.
- Claude put the input checks in the form. I reminded it that rules belong in `Garden`.

## Connecting it to class
- **Classes and objects:** `Garden` keeps a list of `Plant` objects, and each plant has its own list of `CareEvent`s.
- **If statements:** `validatePlant` checks the input and returns a message.
- **Loops:** `search` goes through the plants and keeps the ones that match.

## What I learned
Where the data lives decides how hard the rules are.

## What's next
I'd add undo for care events.
