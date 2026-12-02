# Demo Script
<!-- Written with /demo-prep on Dec 2. About 3 minutes. Hits every major requirement, one error case,
summaries updating, and save → close → reopen. The numbers below were worked out from data/sprout.txt (Day 12). -->

**The story:** Jordan has 7 houseplants in 3 rooms and just got back from a long weekend. They open Sprout to see
who's thirsty, catch up on care, and set up a new plant.

**Reset before demo:** the app saves back to `data/sprout.txt` (Save button + save on close), so put the sample file
back first: in Terminal, in the project folder, run `git restore data/sprout.txt`, then check that line 1 says `DAY|12`.
Then `bash run.sh`. Starting point: Day 12, 3 rooms, 7 plants, **2 Overdue · 1 Due Today · 4 OK**,
most overdue **Pothos (2 days)**.

| # | Click / do | Say (one sentence) | Requirement shown |
|---|---|---|---|
| 1 | Launch the app (`bash run.sh`). Point at the day label, the Status column, and the Summary bar. | "It's Day 12 for Jordan, and the summary already says 2 plants are overdue, and Pothos is the worst at 2 days." | Sample data file · 3 linked kinds of objects in `ArrayList`s · calculated summaries |
| 2 | Type `pot` in Search → **Enter** → Room filter **Kitchen** → Status filter **Overdue**. Then clear the search (**Enter**) and set both filters back to **Any room / Any status**. | "Search, room, and status all apply at once, so only Pothos is left." | Search by name + filters |
| 3 | Select **Pothos** → **Log Care** → Water, Day `12`, note `leaves yellowing` → OK. | "Jordan waters the Pothos: it turns OK, the note is on top of its **History…** window, Overdue drops to 1, and most overdue becomes Fern." | Add data · status calculated from the log (D3) · **summary updating** |
| 4 | With Pothos selected → **Log Care** → Day `20` → OK. Read the pop-up, then Cancel. | "You can't log care for a day that hasn't happened yet, and Sprout says exactly why." | **Error case** (validation with a clear message) |
| 5 | **Add Plant** → name `pothos ` (with a space), room Kitchen, interval 7 → OK. Read the pop-up. Then change the name to `Monstera`, last watered `12` → OK. | "Names are unique even with different capitals and spaces, and it suggests 'Kitchen Pothos'; Monstera goes in fine as OK." | Validation · add main data · OK count +1 |
| 6 | Click **Rooms…** → select **Kitchen** → **Delete**. Read the pop-up. | "A room with plants in it can't be deleted, so no plant ends up in a room that doesn't exist." | Consistency rule 1 |
| 7 | Still in the Rooms window, with Kitchen selected → **Rename** → `Galley` → **Done**. | "Every Kitchen plant now says Galley, because each plant points at the same Room object." | Edit main data · objects hold references (Moment A) |
| 8 | Click **Next Day** 3 times (Day 15). | "Three days later, Monstera is still OK, but Basil, Fern, Peace Lily, and the Begonia are overdue, and Fern is the worst at 4 days." | My twist: day counter · status + summaries recalculate |
| 9 | Select **Cactus** → **Delete Plant** → "Delete Cactus and its 2 care events?" → OK. | "Deleting a plant deletes its history too, and the Repot count drops to 0." | Remove main data · consistency rule 2 · no double-counting |
| 10 | Click **Save** → close with the X → `bash run.sh` again. | "Everything comes back: Day 15, Galley, Monstera, the yellowing note, and no Cactus." | **Save → close → reopen** |

**If I'm short on time:** skip step 7 (the Moment A slide covers it) and click Next Day only once in step 8.

## How I checked these steps (honest note)
Claude can't see or click the app. `screencapture` didn't work on my Mac, so during the build I used a scratch Java program
**outside the project** that starts the real `Main`, clicks the real buttons with `doClick()`, types into the real
dialogs, reads the pop-up messages, and paints the window to a PNG (that's how `images/app-main.png` was made). Save/load
was checked on a scratch **copy** of the project so `data/sprout.txt` stayed safe. The driver isn't in the repo, so
**before Dec 9 I will click this whole script by hand** with `bash run.sh` and a timer.

## Backup plan
- Screenshots in the slides: `images/app-main.png` (Day 12 start). Before Dec 9, take a few more by hand while rehearsing
  (after step 3, the step 4 error pop-up, and the reopened app after step 10).
- If the app won't start: switch to the screenshots and tell the same story from them.
- If a step goes wrong live: say what *should* happen, move on, and redo `git restore data/sprout.txt` before the next run.
- Demo from a **fresh download** of the repo (`git clone` into a new folder → `bash run.sh`), the same way the
  instructor will run it.
