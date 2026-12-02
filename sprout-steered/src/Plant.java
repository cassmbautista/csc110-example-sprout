// One houseplant: its name, room, water interval, and its own care history.
// It works out last watered, status, and days overdue from that history.
// Today is passed in as a parameter, because Garden owns the day (D3, D18).
import java.util.ArrayList;

public class Plant {
    public static final String OVERDUE = "Overdue";
    public static final String DUE_TODAY = "Due Today";
    public static final String OK = "OK";

    private String name;
    private Room room;
    private int waterInterval;
    private ArrayList<CareEvent> careEvents;

    public Plant(String name, Room room, int waterInterval) {
        this.name = name;
        this.room = room;
        this.waterInterval = waterInterval;
        this.careEvents = new ArrayList<CareEvent>();
    }

    public String getName() {
        return name;
    }

    public Room getRoom() {
        return room;
    }

    public int getWaterInterval() {
        return waterInterval;
    }

    // Setters: only Garden calls these, after checking (D17).
    public void setName(String name) {
        this.name = name;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public void setWaterInterval(int waterInterval) {
        this.waterInterval = waterInterval;
    }

    // Returns a NEW list holding the SAME event objects, so callers can't add to the real list,
    // but an event they pick is still the real one and can be deleted with == (D13).
    public ArrayList<CareEvent> getCareEvents() {
        ArrayList<CareEvent> copy = new ArrayList<CareEvent>();
        for (CareEvent event : careEvents) {
            copy.add(event);
        }
        return copy;
    }

    // Only Garden calls this, after checking the event.
    public void addCareEvent(CareEvent event) {
        careEvents.add(event);
    }

    // Removes that exact object (==), not just one that looks the same (D13).
    public void removeCareEvent(CareEvent event) {
        for (int i = 0; i < careEvents.size(); i++) {
            if (careEvents.get(i) == event) {
                careEvents.remove(i);
                return;
            }
        }
    }

    // The largest day among Water events. 0 means "never watered" (days start at 1).
    public int getLastWatered() {
        int last = 0;
        for (CareEvent event : careEvents) {
            if (event.getType().equals(CareEvent.WATER) && event.getDay() > last) {
                last = event.getDay();
            }
        }
        return last;
    }

    public String getStatus(int today) {
        int lastWatered = getLastWatered();
        if (lastWatered == 0) {
            return DUE_TODAY;
        }
        int dueDay = lastWatered + waterInterval;
        if (today > dueDay) {
            return OVERDUE;
        } else if (today == dueDay) {
            return DUE_TODAY;
        } else {
            return OK;
        }
    }

    // How many days past the due day. 0 unless the plant is Overdue.
    public int getDaysOverdue(int today) {
        if (!getStatus(today).equals(OVERDUE)) {
            return 0;
        }
        int dueDay = getLastWatered() + waterInterval;
        return today - dueDay;
    }

    public String toString() {
        return name;
    }
}
