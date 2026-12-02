# Concept Map
<!-- Filled by /final-writeup (Part 1) on Dec 2. Line numbers are from commit 3e8dced. Mark your top 3 with ⭐ for the slides. -->

## CSC110 concepts in my code
| Concept | Where (File → method) | How it's used here |
|---|---|---|
| Classes & objects | `Plant.java:6` → `Plant` · `Room.java:3` → `Room` | Each houseplant and each room is its own object, and `Garden` keeps lists of them. |
| ⭐ Objects that hold references to other objects | `Plant.java:12` → field `room` · `Plant.java:14` → field `careEvents` | A Plant points to the real `Room` object (so renaming the room reaches every plant, D9) and owns its own list of `CareEvent`s (D14). |
| Constructors (`this`) | `Plant.java:16` → `Plant(name, room, waterInterval)` · `Garden.java:24` → `Garden(int startDay)` | `Plant` uses `this.name = name` and starts an empty history. `Garden(startDay)` sets up both lists and refuses a day below 1. |
| ⭐ Encapsulation (`private` + getters/setters) | `Plant.java:11-14` → private fields · `Garden.java:46` → `getRooms()` | All fields are `private`. The list getters return a **copy**, so the UI can read the rooms but can't add to Garden's real list (D17). |
| `toString` / helper methods | `Room.java:20` → `toString()` · `Garden.java:278` → `sameName()` | `toString` returns the room's name, so a dropdown can show Room objects directly. `sameName` is one small helper that every duplicate check reuses. |
| Methods with parameters & return values | `Plant.java:84` → `getStatus(int today)` · `Garden.java:106` → `addPlant(...)` | `getStatus` gets today as a parameter and returns "Overdue", "Due Today", or "OK". `addPlant` returns `""` if it worked, or else the error message (D15). |
| `if / else` validation | `Garden.java:332` → `checkPlant()` · `Plant.java:84` → `getStatus()` | `checkPlant` checks name → room → duplicate → interval → max 365, and returns at the first problem. `getStatus` is an `if / else if / else` on the due day. |
| ⭐ Loops: for-each | `Plant.java:74` → `getLastWatered()` | Goes through every care event and keeps the largest Water day. |
| Loops: index `for` (backwards) | `MainWindow.java:324` → `refreshHistory()` | `for (int i = size - 1; i >= 0; i--)` shows the newest-logged event on top without sorting (D13). |
| Loops: `while` | `SproutFile.java:104` → `readGarden()` | `while (reader.hasNextLine())` reads the save file one line at a time. |
| `==` vs `.equals` | `Plant.java:66` → `removeCareEvent()` · `Garden.java:279` → `sameName()` | `==` finds the exact CareEvent object the user picked. `.equals` compares names as text. |
| `ArrayList` (add / remove / get / size) | `Garden.java:122` → `addPlant()` · `Plant.java:64` → `removeCareEvent()` | `plants.add(plant)` adds a checked plant. `removeCareEvent` uses `size()`, `get(i)` and `remove(i)` to delete one event. |
| Searching / filtering a list | `Garden.java:198` → `search()` · `Garden.java:175` → `findRoomByName()` | `search` builds a **new** list of the plants that match name AND room AND status. `findRoomByName` returns the room, or `null` if it isn't found. |
| Arrays (1D or 2D) | `SproutFile.java:136` → `loadLine()` | `line.split("\\|", -1)` turns one save-file line into a `String[] parts`, and `parts.length` checks the field count. **2D arrays: not used.** |
| `String` methods | `Garden.java:262` → `isWholeNumber()` · `Garden.java:279` → `sameName()` | `isWholeNumber` uses `length()` and `charAt(i)` to check every character is a digit (D21). `sameName` uses `trim()`, `toLowerCase()`, and `equals()`. |
| Calculations / accumulators | `Garden.java:212` → `countByStatus()` · `Garden.java:245` → `getMostOverduePlant()` | A counter loop counts each plant once (no double-counting). A max loop with `>` finds the most overdue plant, and the first one wins a tie (D11). |
| Testing with JUnit | `GardenTest.java:177` → `mostOverdueTieGoesToFirstPlant()` | Proves D11. When I changed `>` to `>=` on a scratch copy, this test failed. |
| Not used | n/a | `Scanner` keyboard input (the app uses Swing forms instead), `do-while`, `break` (loops stop with `return` instead, e.g. `Plant.java:68`), casting, 2D arrays. |

## Beyond CSC110 (Claude wrote these; I can describe what they do)
| Topic | Where | What it does |
|---|---|---|
| Swing GUI + `extends` (inheritance) | `MainWindow.java:29` (`extends JFrame`), `PlantDialog.java:17` / `CareDialog.java:17` (`extends JDialog`) | Makes the main window and the two pop-up forms. `extends` lets them use everything a Swing window can already do. |
| Pop-up messages | `MainWindow.java:431` → `showError()` | Shows Garden's error message in a `JOptionPane` box. |
| Lambdas in button listeners | `MainWindow.java:102` → `e -> nextDayClicked()` | A tiny method Swing runs when the button is clicked. Each listener has a comment naming the Garden method it calls. |
| Window-closing listener | `MainWindow.java:78-82` → `windowClosing()` | The X button saves first (save on close) instead of just closing. |
| File saving / loading | `SproutFile.java:37` → `save()` · `SproutFile.java:70` → `load()` | `PrintWriter` writes `data/sprout.txt`. `Scanner(File)` reads it back, just like reading the keyboard. |
| Exceptions (`try/catch`) | `SproutFile.java:45` and `:86` → `catch (FileNotFoundException e)` | If the file can't be opened, the program shows a message instead of crashing. Only `SproutFile` uses try/catch. |
| `static final` constants and a `static` method | `Garden.java:8-10` → `ANY_ROOM`, `MAX_WATER_INTERVAL` · `Garden.java:262` → `isWholeNumber()` | Fixed values that are written down once. `isWholeNumber` is `static` so the loader can use it before a Garden exists. |
| Swing event thread / ending the program | `Main.java:9` → `invokeLater` · `MainWindow.java:466` → `System.exit(0)` | Swing needs windows created on its own thread. `System.exit(0)` ends the program after saving. |

## My top 3 ⭐ and why they matter (in my words)
<!-- YOU: pick 3 rows above, put ⭐ in front of the concept name, and write 1–2 sentences each in your own words. -->
1. **Objects that hold references to other objects.** A Plant doesn't store "Kitchen" as text. It points at the actual Room object, so when I rename Kitchen every plant in it shows the new name and nothing has to be updated. This is also why my UI hands Garden the object you clicked instead of a name or row number (D16).
2. **For-each loops (the max loop in `getLastWatered`).** Last watered isn't saved anywhere. Every time it's needed, the loop goes through the plant's care events and keeps the biggest Water day. It's the same find-the-max loop we did in class, and it means deleting a watering fixes the status by itself.
3. **Encapsulation.** All the fields are private, and `getRooms()` / `getCareEvents()` hand out a copy of the list. The UI can read it but can't add to Garden's real list behind its back, so every change has to go through a Garden method that checks the rules.
