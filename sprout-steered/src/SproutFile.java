// Saves a Garden to a text file (one record per line, fields split by |) and loads it back.
// Loading only uses Garden's own add methods, so a bad line is rejected by the same rules as the UI (D8, D19).
// After load(), it remembers what went wrong: how many lines were skipped, a message, and whether DAY was damaged (D20, D22).
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

public class SproutFile {
    private String path;
    private int skippedCount;
    private String loadMessage;
    private boolean damaged;

    public SproutFile(String path) {
        this.path = path;
        skippedCount = 0;
        loadMessage = "";
        damaged = false;
    }

    public int getSkippedCount() {
        return skippedCount;
    }

    public String getLoadMessage() {
        return loadMessage;
    }

    public boolean isDamaged() {
        return damaged;
    }

    // ---------- Saving ----------

    // Returns "" if it worked, or an error message to show the user.
    public String save(Garden garden) {
        // BEYOND CSC110: try/catch. PrintWriter opens a file for writing; if it can't (no folder, no permission),
        // Java "throws" a FileNotFoundException, and the catch block runs instead of the program crashing.
        try {
            PrintWriter writer = new PrintWriter(new File(path));
            writeGarden(writer, garden);
            writer.close();
            return "";
        } catch (FileNotFoundException e) {
            return "Could not save to " + path + ". Check that the data folder exists.";
        }
    }

    // Order matters (D19): DAY, then ROOMs, then PLANTs, then EVENTs, so the loader meets each name before it's used.
    private void writeGarden(PrintWriter writer, Garden garden) {
        writer.println("DAY|" + garden.getToday());
        for (Room room : garden.getRooms()) {
            writer.println("ROOM|" + room.getName());
        }
        for (Plant plant : garden.getPlants()) {
            writer.println("PLANT|" + plant.getName() + "|" + plant.getRoom().getName() + "|" + plant.getWaterInterval());
        }
        for (Plant plant : garden.getPlants()) {
            for (CareEvent event : plant.getCareEvents()) {
                writer.println("EVENT|" + plant.getName() + "|" + event.getType() + "|" + event.getDay()
                        + "|" + event.getNote());
            }
        }
    }

    // ---------- Loading ----------

    // Always returns a Garden (never null). Read getLoadMessage(), getSkippedCount(), isDamaged() afterwards.
    public Garden load() {
        skippedCount = 0;
        loadMessage = "";
        damaged = false;
        File file = new File(path);
        if (!file.exists()) {
            loadMessage = "No save file found, starting a new garden on Day 1.";
            return new Garden();
        }
        // BEYOND CSC110: try/catch. A Scanner can read a File just like the keyboard, but Java makes us
        // say what happens if the file can't be opened.
        try {
            Scanner reader = new Scanner(file);
            Garden garden = readGarden(reader);
            reader.close();
            return garden;
        } catch (FileNotFoundException e) {
            loadMessage = "Could not open " + path + ", starting a new garden on Day 1.";
            return new Garden();
        }
    }

    // Reads the DAY line first, then every other line. Blank lines are ignored, not counted.
    private Garden readGarden(Scanner reader) {
        int day = 0;
        if (reader.hasNextLine()) {
            day = readDay(reader.nextLine());
        }
        if (day == 0) {
            damaged = true;
            loadMessage = "sprout.txt is damaged, starting fresh.";
            return new Garden();
        }
        Garden garden = new Garden(day);
        while (reader.hasNextLine()) {
            String line = reader.nextLine();
            if (!line.trim().equals("") && !loadLine(garden, line)) {
                skippedCount = skippedCount + 1;
            }
        }
        // Saving rewrites the file from the Garden, so skipped lines are lost at the next save. Say so.
        if (skippedCount == 1) {
            loadMessage = "1 line was skipped because it broke a rule. It will be removed the next time you save.";
        } else if (skippedCount > 1) {
            loadMessage = skippedCount + " lines were skipped because they broke a rule. "
                    + "They will be removed the next time you save.";
        }
        return garden;
    }

    // Returns the day from a line like "DAY|12", or 0 if the line is damaged (days start at 1, so 0 means "bad").
    private int readDay(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length == 2 && parts[0].equals("DAY") && Garden.isWholeNumber(parts[1])) {
            int day = Integer.parseInt(parts[1]);
            if (day >= 1) {
                return day;
            }
        }
        return 0;
    }

    // Splits one line and hands it to the matching Garden method. Returns false if the line was skipped.
    // A missing room or plant gives Garden a null, and Garden rejects it, so no rule is repeated here.
    private boolean loadLine(Garden garden, String line) {
        // The -1 keeps an empty last field, so "EVENT|Pothos|Fertilize|11|" still has 5 parts.
        String[] parts = line.split("\\|", -1);
        String problem = "Unknown line type or wrong number of fields.";
        if (parts[0].equals("ROOM") && parts.length == 2) {
            problem = garden.addRoom(parts[1]);
        } else if (parts[0].equals("PLANT") && parts.length == 4) {
            Room room = garden.findRoomByName(parts[2]);
            problem = garden.addPlant(parts[1], room, parts[3], "");
        } else if (parts[0].equals("EVENT") && parts.length == 5) {
            Plant plant = garden.findPlantByName(parts[1]);
            problem = garden.logCare(plant, parts[2], parts[3], parts[4]);
        }
        return problem.equals("");
    }
}
