// A place in the house, like "Kitchen". Plants point to a Room object,
// so renaming the room once updates it for every plant in it (D9).
public class Room {
    private String name;

    public Room(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    // Only Garden calls this, after checking the new name (D17).
    public void setName(String name) {
        this.name = name;
    }

    // Lets a Swing dropdown show Room objects by their name.
    public String toString() {
        return name;
    }
}
