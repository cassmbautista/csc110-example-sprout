// The manager: owns all rooms, all plants, and today's day number.
// Every change goes through Garden, and Garden checks every rule first.
// Change methods return "" if they worked, or an error message to show the user (D15).
import java.util.ArrayList;

public class Garden {
    // The Room filter's "no filter" option, so no real room may use this name (D30).
    public static final String ANY_ROOM = "Any room";
    // Longest allowed water interval, in days (D31).
    public static final int MAX_WATER_INTERVAL = 365;

    private ArrayList<Room> rooms;
    private ArrayList<Plant> plants;
    private int today;

    // A brand-new garden starts on Day 1.
    public Garden() {
        rooms = new ArrayList<Room>();
        plants = new ArrayList<Plant>();
        today = 1;
    }

    // Used when loading a saved garden on a later day.
    public Garden(int startDay) {
        rooms = new ArrayList<Room>();
        plants = new ArrayList<Plant>();
        if (startDay < 1) {
            today = 1;
        } else {
            today = startDay;
        }
    }

    // ---------- Day counter (D10: only goes forward) ----------

    public int getToday() {
        return today;
    }

    public void nextDay() {
        today = today + 1;
    }

    // ---------- Reading the lists (copies, so callers can't add to them) ----------

    public ArrayList<Room> getRooms() {
        ArrayList<Room> copy = new ArrayList<Room>();
        for (Room room : rooms) {
            copy.add(room);
        }
        return copy;
    }

    public ArrayList<Plant> getPlants() {
        ArrayList<Plant> copy = new ArrayList<Plant>();
        for (Plant plant : plants) {
            copy.add(plant);
        }
        return copy;
    }

    // ---------- Rooms ----------

    public String addRoom(String name) {
        String problem = checkRoomName(name);
        if (!problem.equals("")) {
            return problem;
        }
        Room existing = findRoomByName(name);
        if (existing != null) {
            return "A room named \"" + existing.getName() + "\" already exists.";
        }
        rooms.add(new Room(name.trim()));
        return "";
    }

    // Same name rules as addRoom, but the room itself is skipped in the duplicate check (D12).
    public String renameRoom(Room room, String newName) {
        String problem = checkRoomName(newName);
        if (!problem.equals("")) {
            return problem;
        }
        for (Room other : rooms) {
            if (other != room && sameName(other.getName(), newName)) {
                return "A room named \"" + other.getName() + "\" already exists.";
            }
        }
        room.setName(newName.trim());
        return "";
    }

    public String deleteRoom(Room room) {
        int count = countPlantsInRoom(room);
        if (count == 1) {
            return room.getName() + " still has 1 plant. Move or delete it first.";
        } else if (count > 1) {
            return room.getName() + " still has " + count + " plants. Move or delete them first.";
        }
        rooms.remove(room);
        return "";
    }

    // ---------- Plants ----------

    // Checks everything first (including the optional last-watered day), and only then adds (D6, D23).
    public String addPlant(String name, Room room, String intervalText, String lastWateredText) {
        if (rooms.size() == 0) {
            return "Add a room before adding a plant.";
        }
        String problem = checkPlant(null, name, room, intervalText);
        if (!problem.equals("")) {
            return problem;
        }
        boolean hasLastWatered = !lastWateredText.trim().equals("");
        if (hasLastWatered) {
            problem = checkCareDay(lastWateredText);
            if (!problem.equals("")) {
                return problem;
            }
        }
        Plant plant = new Plant(name.trim(), room, Integer.parseInt(intervalText.trim()));
        plants.add(plant);
        if (hasLastWatered) {
            logCare(plant, CareEvent.WATER, lastWateredText, "");
        }
        return "";
    }

    // Same rules as addPlant; the plant skips itself in the duplicate check (D12). History stays attached.
    public String editPlant(Plant plant, String newName, Room newRoom, String intervalText) {
        String problem = checkPlant(plant, newName, newRoom, intervalText);
        if (!problem.equals("")) {
            return problem;
        }
        plant.setName(newName.trim());
        plant.setRoom(newRoom);
        plant.setWaterInterval(Integer.parseInt(intervalText.trim()));
        return "";
    }

    // Its care events live inside the plant, so they go with it (D14).
    public void deletePlant(Plant plant) {
        plants.remove(plant);
    }

    // ---------- Care events ----------

    public String logCare(Plant plant, String type, String dayText, String note) {
        if (plant == null) {
            return "Pick a plant first.";
        }
        if (!type.equals(CareEvent.WATER) && !type.equals(CareEvent.FERTILIZE)
                && !type.equals(CareEvent.REPOT)) {
            return "Care type must be Water, Fertilize, or Repot.";
        }
        String problem = checkCareDay(dayText);
        if (!problem.equals("")) {
            return problem;
        }
        if (note.contains("|")) {
            return "Note can't contain the | character.";
        }
        plant.addCareEvent(new CareEvent(type, Integer.parseInt(dayText.trim()), note.trim()));
        return "";
    }

    // Removes that exact event object (D13).
    public void deleteCareEvent(Plant plant, CareEvent event) {
        plant.removeCareEvent(event);
    }

    // Logs a Water event for today on every plant in the list (the "water several at once" button).
    // Plants already watered today are skipped, so a double-click can't log the same watering twice.
    // Each one goes through logCare, so the same rules apply as watering one plant at a time.
    public String waterToday(ArrayList<Plant> plants) {
        if (plants.size() == 0) {
            return "Pick at least one plant first.";
        }
        int watered = 0;
        for (Plant plant : plants) {
            if (plant.getLastWatered() != today) {
                String problem = logCare(plant, CareEvent.WATER, "" + today, "");
                if (!problem.equals("")) {
                    return problem;
                }
                watered++;
            }
        }
        if (watered == 0) {
            return "Already watered today. (Use Log Care to add another watering on purpose.)";
        }
        return "";
    }

    // ---------- Lookups (only for the loader and duplicate checks, D16) ----------

    // Returns null if there is no room with that name.
    public Room findRoomByName(String name) {
        for (Room room : rooms) {
            if (sameName(room.getName(), name)) {
                return room;
            }
        }
        return null;
    }

    // Returns null if there is no plant with that name.
    public Plant findPlantByName(String name) {
        for (Plant plant : plants) {
            if (sameName(plant.getName(), name)) {
                return plant;
            }
        }
        return null;
    }

    // ---------- Search and summaries ----------

    // Name "contains" text (ignoring capitals). A null room or "" status means "any".
    // All three filters must match at once.
    public ArrayList<Plant> search(String text, Room roomFilter, String statusFilter) {
        String wanted = text.trim().toLowerCase();
        ArrayList<Plant> found = new ArrayList<Plant>();
        for (Plant plant : plants) {
            boolean nameMatches = plant.getName().toLowerCase().contains(wanted);
            boolean roomMatches = roomFilter == null || plant.getRoom() == roomFilter;
            boolean statusMatches = statusFilter.equals("") || plant.getStatus(today).equals(statusFilter);
            if (nameMatches && roomMatches && statusMatches) {
                found.add(plant);
            }
        }
        return found;
    }

    public int countByStatus(String status) {
        int count = 0;
        for (Plant plant : plants) {
            if (plant.getStatus(today).equals(status)) {
                count++;
            }
        }
        return count;
    }

    public int countPlantsInRoom(Room room) {
        int count = 0;
        for (Plant plant : plants) {
            if (plant.getRoom() == room) {
                count++;
            }
        }
        return count;
    }

    public int countEventsByType(String type) {
        int count = 0;
        for (Plant plant : plants) {
            for (CareEvent event : plant.getCareEvents()) {
                if (event.getType().equals(type)) {
                    count++;
                }
            }
        }
        return count;
    }

    // Max loop with > (not >=), so the first plant wins a tie (D11). null means nothing is overdue.
    public Plant getMostOverduePlant() {
        Plant most = null;
        int mostDays = 0;
        for (Plant plant : plants) {
            int days = plant.getDaysOverdue(today);
            if (days > mostDays) {
                most = plant;
                mostDays = days;
            }
        }
        return most;
    }

    // ---------- Number check (D21: a loop instead of try/catch) ----------

    // True only for 1 to 9 digits and nothing else (no spaces, no minus sign).
    // 9 digits always fits in an int, so Integer.parseInt can't crash afterwards.
    public static boolean isWholeNumber(String text) {
        if (text.length() == 0 || text.length() > 9) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    // ---------- Private helpers ----------

    // Same name ignoring capitals and leading/trailing spaces.
    private boolean sameName(String a, String b) {
        return a.trim().toLowerCase().equals(b.trim().toLowerCase());
    }

    private String checkName(String name) {
        if (name.trim().equals("")) {
            return "Name can't be blank.";
        }
        if (name.contains("|")) {
            return "Name can't contain the | character.";
        }
        return "";
    }

    // Plant names follow checkName; room names also can't be the filter's "Any room" (D30).
    private String checkRoomName(String name) {
        String problem = checkName(name);
        if (!problem.equals("")) {
            return problem;
        }
        if (sameName(name, ANY_ROOM)) {
            return "\"" + ANY_ROOM + "\" is used by the Room filter. Pick a different room name.";
        }
        return "";
    }

    // Text must be a whole number of 1 or more. Trims first, so "7 " is OK (D24),
    // then uses the strict isWholeNumber. "abc" and "0" get the same message.
    private String checkWholeNumber(String text, String label) {
        String message = label + " must be a whole number of 1 or more.";
        if (!isWholeNumber(text.trim())) {
            return message;
        }
        if (Integer.parseInt(text.trim()) < 1) {
            return message;
        }
        return "";
    }

    // Day must be a whole number from 1 to today (D5).
    private String checkCareDay(String dayText) {
        String problem = checkWholeNumber(dayText, "Day");
        if (!problem.equals("")) {
            return problem;
        }
        int day = Integer.parseInt(dayText.trim());
        if (day > today) {
            return "You can't log care for a future day (today is Day " + today + ").";
        }
        return "";
    }

    // Shared by addPlant and editPlant. "self" is the plant being edited, or null when adding (D12).
    // Only Add suggests a new name; Edit just says it already exists.
    private String checkPlant(Plant self, String name, Room room, String intervalText) {
        String problem = checkName(name);
        if (!problem.equals("")) {
            return problem;
        }
        if (room == null) {
            return "Pick a room for the plant.";
        }
        for (Plant other : plants) {
            if (other != self && sameName(other.getName(), name)) {
                String message = "A plant named \"" + other.getName() + "\" already exists.";
                if (self == null) {
                    message = message + " Try a different name, like \""
                            + room.getName() + " " + other.getName() + "\".";
                }
                return message;
            }
        }
        problem = checkWholeNumber(intervalText, "Water interval");
        if (!problem.equals("")) {
            return problem;
        }
        if (Integer.parseInt(intervalText.trim()) > MAX_WATER_INTERVAL) {
            return "Water interval can't be more than " + MAX_WATER_INTERVAL + " days.";
        }
        return "";
    }
}
