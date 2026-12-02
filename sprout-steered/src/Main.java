// Starts Sprout. For now it builds a sample garden in code (same data as the prototype, Day 12).
// When save/load is built (F8), SproutFile.load() replaces buildSampleGarden().
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Garden garden = buildSampleGarden();
        // BEYOND CSC110: Swing windows must be created on the "event thread"; invokeLater does that.
        SwingUtilities.invokeLater(() -> new MainWindow(garden).setVisible(true));
    }

    // Temporary sample data. It goes through Garden's own methods, so it obeys every rule,
    // the same way SproutFile will load the real file. (Name lookups are OK here: this plays the loader, D16.)
    private static Garden buildSampleGarden() {
        Garden garden = new Garden(12);
        garden.addRoom("Kitchen");
        garden.addRoom("Bedroom");
        garden.addRoom("Living Room");
        Room kitchen = garden.findRoomByName("Kitchen");
        Room bedroom = garden.findRoomByName("Bedroom");
        Room living = garden.findRoomByName("Living Room");
        garden.addPlant("Pothos", kitchen, "3", "");
        garden.addPlant("Basil", kitchen, "2", "");
        garden.addPlant("Snake Plant", bedroom, "14", "");
        garden.addPlant("Fern", bedroom, "2", "");
        garden.addPlant("Peace Lily", living, "4", "");
        garden.addPlant("Spotted Begonia", living, "5", "");
        garden.addPlant("Cactus", living, "21", "");
        addSampleCare(garden);
        return garden;
    }

    private static void addSampleCare(Garden garden) {
        garden.logCare(garden.findPlantByName("Pothos"), CareEvent.WATER, "4", "");
        garden.logCare(garden.findPlantByName("Pothos"), CareEvent.FERTILIZE, "5", "");
        garden.logCare(garden.findPlantByName("Pothos"), CareEvent.WATER, "7", "leaves droopy");
        garden.logCare(garden.findPlantByName("Basil"), CareEvent.WATER, "11", "");
        garden.logCare(garden.findPlantByName("Snake Plant"), CareEvent.WATER, "1", "");
        garden.logCare(garden.findPlantByName("Fern"), CareEvent.WATER, "9", "misted too");
        garden.logCare(garden.findPlantByName("Peace Lily"), CareEvent.WATER, "8", "");
        garden.logCare(garden.findPlantByName("Spotted Begonia"), CareEvent.WATER, "9", "");
        garden.logCare(garden.findPlantByName("Cactus"), CareEvent.WATER, "2", "");
        garden.logCare(garden.findPlantByName("Cactus"), CareEvent.REPOT, "3", "bigger pot");
    }
}
