# Demo Script
<!-- Written with /demo-prep on Dec 2. About 3 minutes. Hits every major requirement, one error case,
summaries updating, and save → close → reopen. The numbers below were worked out from data/sprout.txt (Day 12). -->

**The story:** Jordan has 7 houseplants in 3 rooms and just got back from a long weekend. They open Sprout to see
who's thirsty, catch up on care, and set up a new plant.

**Reset before demo:** the app saves back to `data/sprout.txt` (Save button + save on close), so put the sample file
back first: in Terminal, in the project folder, run `git restore data/sprout.txt`, then check that line 1 says `DAY|12`.
Then `bash run.sh`. Starting point: Day 12, 3 rooms, 7 plants, **2 Overdue · 1 Due Today · 4 OK**,
most overdue **Pothos (2 days)**. *(Numbers checked against the code after the UI update.)*

| # | Click / do | Say (one sentence) | Requirement shown |
|---|---|---|---|
| 1 | Launch the app (`bash run.sh`). Point at the red rows and the chips at the bottom. | "It's Day 12 for Jordan: the chips say 2 plants are overdue, and Pothos is the worst at 2 days." | Sample data file · calculated summaries |
| 2 | Status filter → **Overdue** (title says *showing 2 of 7*). Type `pot` in Search. Then click **Show all**. | "Filters and search work together and update as I type: only Pothos is overdue *and* matches 'pot'." | Search by name + filters |
| 3 | Click **Pothos**, Cmd/Ctrl-click **Fern** → **Water 2 Today**. | "Jordan waters both at once: they turn OK, the chips drop to 0 Overdue, and nothing is most overdue anymore." | Add data · status calculated from the log (D3) · **summary updating** |
| 4 | With both still picked, click **Water 2 Today** again. Read the pop-up. | "A double-click can't log the same watering twice." | **Error case** (a rule with a clear message) |
| 5 | Click **Basil** → **Log Care…** → Fertilize, Day `20` → OK. Read the pop-up. Change the day to `12`, note `half strength` → OK. Then **History…** → Close. | "No care on a day that hasn't happened yet. On Day 12 it saves, and the note is on top of Basil's history." | **Error case** · history newest first |
| 6 | **Add Plant** → name `pothos ` (with a space), Kitchen, every 7 → OK. Read the pop-up. Change the name to `Monstera`, last watered `12` → OK. | "Names are unique even with different capitals and spaces, and it suggests 'Kitchen Pothos'. Monstera goes in as OK." | Validation · add main data |
| 7 | **Rooms…** → **Kitchen** → **Delete**. Read the pop-up. Then **Rename** → `Galley` → **Done**. | "A room with plants can't be deleted. Renaming it changes every Kitchen plant to Galley, because each plant points at the same Room object." | Consistency rule 1 · objects hold references (Moment A) |
| 8 | Click **Next Day** 3 times (Day 15). | "Three days later: 4 overdue, and Peace Lily is the worst at 3 days. Monstera is still OK." | My twist: day counter · statuses + summary recalculate |
| 9 | Click **Cactus** → **Delete** → "Delete Cactus and its 2 care events?" → OK. | "Deleting a plant deletes its history too: the repot count drops to 0." | Remove main data · consistency rule 2 |
| 10 | Click **Save** → close with the X → `bash run.sh` again. | "Everything comes back: Day 15, Galley, Monstera, Basil's note, and no Cactus." | **Save → close → reopen** |

**If I'm short on time:** skip step 4 and the History part of step 5.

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
