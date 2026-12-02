// One act of care for a plant: a type (Water, Fertilize, Repot), the day it happened,
// and an optional note. It doesn't know which plant it belongs to (D14).
public class CareEvent {
    public static final String WATER = "Water";
    public static final String FERTILIZE = "Fertilize";
    public static final String REPOT = "Repot";

    private String type;
    private int day;
    private String note;

    public CareEvent(String type, int day, String note) {
        this.type = type;
        this.day = day;
        this.note = note;
    }

    public String getType() {
        return type;
    }

    public int getDay() {
        return day;
    }

    public String getNote() {
        return note;
    }
}
