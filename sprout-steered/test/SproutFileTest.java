import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Tests saving and loading. These tests NEVER touch data/sprout.txt.
// BEYOND CSC110: @TempDir makes JUnit create a brand-new empty folder for each test and delete it afterwards.
public class SproutFileTest {

    @TempDir
    File tempFolder;

    private String testPath() {
        return new File(tempFolder, "test-sprout.txt").getPath();
    }

    // BEYOND CSC110: Files.writeString writes a whole String to a file; "throws Exception" lets the test skip try/catch.
    private void writeTestFile(String text) throws Exception {
        Files.writeString(new File(testPath()).toPath(), text);
    }

    @Test
    void saveThenLoadGivesSameGarden() {
        Garden garden = new Garden(12);
        garden.addRoom("Kitchen");
        garden.addRoom("Empty Room");
        garden.addPlant("Pothos", garden.findRoomByName("Kitchen"), "3", "");
        Plant pothos = garden.findPlantByName("Pothos");
        garden.logCare(pothos, CareEvent.WATER, "10", "leaves yellowing");
        garden.logCare(pothos, CareEvent.FERTILIZE, "11", "");
        garden.logCare(pothos, CareEvent.WATER, "4", "older log");

        SproutFile file = new SproutFile(testPath());
        assertEquals("", file.save(garden));
        Garden loaded = file.load();

        assertEquals(0, file.getSkippedCount());
        assertEquals(12, loaded.getToday());
        assertEquals(2, loaded.getRooms().size());
        assertEquals("Empty Room", loaded.getRooms().get(1).getName());
        Plant loadedPothos = loaded.findPlantByName("Pothos");
        assertNotNull(loadedPothos);
        assertEquals("Kitchen", loadedPothos.getRoom().getName());
        assertEquals(3, loadedPothos.getWaterInterval());
        ArrayList<CareEvent> events = loadedPothos.getCareEvents();
        assertEquals(3, events.size());
        assertEquals("leaves yellowing", events.get(0).getNote());
        assertEquals(CareEvent.FERTILIZE, events.get(1).getType());
        assertEquals("", events.get(1).getNote());  // the empty note at the end of a line survives
        assertEquals(4, events.get(2).getDay());    // logged order is kept (D13)
    }

    @Test
    void badLineIsSkippedAndCounted() throws Exception {
        writeTestFile("DAY|12\nROOM|Kitchen\nPLANT|Pothos|Kitchen|3\n"
                + "EVENT|Ghost Fern|Water|5|\nEVENT|Pothos|Water|10|\n");
        SproutFile file = new SproutFile(testPath());
        Garden loaded = file.load();

        assertEquals(1, file.getSkippedCount());
        assertEquals("1 line was skipped because it broke a rule. It will be removed the next time you save.",
                file.getLoadMessage());
        assertFalse(file.isDamaged());
        assertEquals(1, loaded.getPlants().size());
        assertEquals(1, loaded.findPlantByName("Pothos").getCareEvents().size());
    }

    @Test
    void damagedDayLineStartsEmptyAndIsDamaged() throws Exception {
        writeTestFile("DAY|twelve\nROOM|Kitchen\n");
        SproutFile file = new SproutFile(testPath());
        Garden loaded = file.load();

        assertTrue(file.isDamaged());
        assertEquals(1, loaded.getToday());
        assertEquals(0, loaded.getRooms().size());
        assertEquals("sprout.txt is damaged, starting fresh.", file.getLoadMessage());
    }
}
