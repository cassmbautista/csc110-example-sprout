import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

// Tests the rules Garden checks. "" means a change worked; anything else is an error message (D15).
// Rooms and plants are passed in as objects, never as names (D16).
public class GardenTest {

    // A Garden on Day 12 with two rooms: Kitchen (index 0) and Bedroom (index 1).
    private Garden makeGarden() {
        Garden garden = new Garden(12);
        garden.addRoom("Kitchen");
        garden.addRoom("Bedroom");
        return garden;
    }

    // ---------- Name rules ----------

    @Test
    void rejectsBlankRoomName() {
        Garden garden = new Garden(12);
        assertNotEquals("", garden.addRoom("   "));
        assertEquals(0, garden.getRooms().size());
    }

    @Test
    void rejectsDuplicateNameIgnoringCapitalsAndSpaces() {
        Garden garden = makeGarden();
        assertNotEquals("", garden.addRoom("kitchen "));
        assertEquals(2, garden.getRooms().size());
    }

    // Exact wording matters here: this message is shown live in the demo (prototype spec).
    @Test
    void duplicatePlantMessageSuggestsRoomPlusName() {
        Garden garden = makeGarden();
        Room kitchen = garden.getRooms().get(0);
        Room bedroom = garden.getRooms().get(1);
        garden.addPlant("Pothos", kitchen, "3", "");
        String message = garden.addPlant("pothos ", bedroom, "3", "");
        assertEquals("A plant named \"Pothos\" already exists. Try a different name, like \"Bedroom Pothos\".",
                message);
        assertEquals(1, garden.getPlants().size());
    }

    // The duplicate-room message names the room that already exists, not what the user typed.
    @Test
    void duplicateRoomMessageUsesExistingRoomName() {
        Garden garden = makeGarden();
        assertEquals("A room named \"Kitchen\" already exists.", garden.addRoom("kitchen "));
    }

    @Test
    void renameDuplicateMessageUsesExistingRoomName() {
        Garden garden = makeGarden();
        Room bedroom = garden.getRooms().get(1);
        assertEquals("A room named \"Kitchen\" already exists.", garden.renameRoom(bedroom, " kitchen"));
        assertEquals("Bedroom", bedroom.getName());
    }

    @Test
    void renamingToOwnNameWithNewCapitalsIsAllowed() {
        Garden garden = makeGarden();
        Room kitchen = garden.getRooms().get(0);
        assertEquals("", garden.renameRoom(kitchen, "KITCHEN"));
        assertEquals("KITCHEN", kitchen.getName());
    }

    // "Any room" is the Room filter's own option, so a room can't take that name, on add or rename (D30).
    @Test
    void roomCannotBeNamedAnyRoom() {
        Garden garden = makeGarden();
        Room kitchen = garden.getRooms().get(0);
        assertNotEquals("", garden.addRoom("any ROOM "));
        assertNotEquals("", garden.renameRoom(kitchen, "Any room"));
        assertEquals(2, garden.getRooms().size());
        assertEquals("Kitchen", kitchen.getName());
    }

    // ---------- Whole-number check (D21) ----------

    @Test
    void isWholeNumberRejectsEmpty() {
        assertFalse(Garden.isWholeNumber(""));
    }

    @Test
    void isWholeNumberRejectsMinusLettersAndTooLong() {
        assertFalse(Garden.isWholeNumber("-3"));
        assertFalse(Garden.isWholeNumber("12a"));
        assertFalse(Garden.isWholeNumber("99999999999"));
    }

    @Test
    void isWholeNumberAcceptsLeadingZeros() {
        assertTrue(Garden.isWholeNumber("007"));
    }

    // ---------- Adding plants (D23, D24) ----------

    @Test
    void intervalWithTrailingSpaceIsAccepted() {
        Garden garden = makeGarden();
        Room kitchen = garden.getRooms().get(0);
        assertEquals("", garden.addPlant("Ivy", kitchen, "7 ", ""));
        assertEquals(1, garden.getPlants().size());
    }

    // Water interval is 1..365 (D31). 365 is the edge and is allowed.
    @Test
    void intervalOver365IsRejected() {
        Garden garden = makeGarden();
        Room kitchen = garden.getRooms().get(0);
        assertNotEquals("", garden.addPlant("Aloe", kitchen, "999999999", ""));
        assertNotEquals("", garden.addPlant("Aloe", kitchen, "366", ""));
        assertEquals(0, garden.getPlants().size());
        assertEquals("", garden.addPlant("Aloe", kitchen, "365", ""));
    }

    @Test
    void futureLastWateredDayAddsNoPlant() {
        Garden garden = makeGarden();
        Room kitchen = garden.getRooms().get(0);
        assertNotEquals("", garden.addPlant("Ivy", kitchen, "7", "20"));
        assertEquals(0, garden.getPlants().size());
    }

    // ---------- Care events (D5, D13) ----------

    @Test
    void careOnFutureDayOrDayZeroIsRejected() {
        Garden garden = makeGarden();
        garden.addPlant("Pothos", garden.getRooms().get(0), "3", "");
        Plant pothos = garden.getPlants().get(0);
        assertNotEquals("", garden.logCare(pothos, CareEvent.WATER, "20", ""));
        assertNotEquals("", garden.logCare(pothos, CareEvent.WATER, "0", ""));
        assertEquals(0, pothos.getCareEvents().size());
    }

    @Test
    void deletingNewestWaterEventRecalculatesStatus() {
        Garden garden = makeGarden();
        garden.addPlant("Pothos", garden.getRooms().get(0), "3", "");
        Plant pothos = garden.getPlants().get(0);
        garden.logCare(pothos, CareEvent.WATER, "5", "");
        garden.logCare(pothos, CareEvent.WATER, "10", "");
        assertEquals(Plant.OK, pothos.getStatus(12));

        CareEvent newest = pothos.getCareEvents().get(1);
        garden.deleteCareEvent(pothos, newest);

        assertEquals(1, pothos.getCareEvents().size());
        assertEquals(5, pothos.getCareEvents().get(0).getDay());
        assertEquals(Plant.OVERDUE, pothos.getStatus(12));
    }

    // ---------- Consistency: rooms with plants ----------

    @Test
    void deletingRoomWithPlantsIsRejected() {
        Garden garden = makeGarden();
        Room kitchen = garden.getRooms().get(0);
        garden.addPlant("Pothos", kitchen, "3", "");
        assertNotEquals("", garden.deleteRoom(kitchen));
        assertEquals(2, garden.getRooms().size());
    }

    // ---------- Summaries and search ----------

    @Test
    void mostOverdueTieGoesToFirstPlant() {
        Garden garden = makeGarden();
        Room kitchen = garden.getRooms().get(0);
        garden.addPlant("Fern", kitchen, "3", "12");   // OK
        garden.addPlant("Basil", kitchen, "1", "10");  // due 11, 1 day overdue
        garden.addPlant("Mint", kitchen, "1", "10");   // due 11, 1 day overdue
        Plant basil = garden.getPlants().get(1);
        assertSame(basil, garden.getMostOverduePlant());
    }

    // Summaries must never double-count: a plant counts once per status no matter how many
    // events it has, but every single event counts in the events-by-type totals.
    @Test
    void summariesCountEachPlantOnceAndEveryEvent() {
        Garden garden = makeGarden();
        Room kitchen = garden.getRooms().get(0);
        garden.addPlant("Pothos", kitchen, "3", "5");   // Water on Day 5...
        Plant pothos = garden.getPlants().get(0);
        garden.logCare(pothos, CareEvent.WATER, "8", "");
        garden.logCare(pothos, CareEvent.WATER, "11", "");   // ...and 8 and 11: due 14, so OK
        garden.logCare(pothos, CareEvent.FERTILIZE, "9", "");
        garden.addPlant("Basil", kitchen, "1", "10");   // due 11: Overdue
        garden.addPlant("Fern", kitchen, "3", "");      // never watered: Due Today

        assertEquals(1, garden.countByStatus(Plant.OK));        // Pothos once, not 3 times
        assertEquals(1, garden.countByStatus(Plant.OVERDUE));
        assertEquals(1, garden.countByStatus(Plant.DUE_TODAY));
        assertEquals(4, garden.countEventsByType(CareEvent.WATER)); // 3 for Pothos + 1 for Basil
        assertEquals(1, garden.countEventsByType(CareEvent.FERTILIZE));
        assertEquals(0, garden.countEventsByType(CareEvent.REPOT));
    }

    @Test
    void searchAppliesNameRoomAndStatusAtOnce() {
        Garden garden = makeGarden();
        Room kitchen = garden.getRooms().get(0);
        Room bedroom = garden.getRooms().get(1);
        garden.addPlant("Pothos", kitchen, "3", "1");          // match on all three
        garden.addPlant("Pothos Jr", kitchen, "3", "12");      // wrong status (OK)
        garden.addPlant("Golden Pothos", bedroom, "3", "1");   // wrong room
        garden.addPlant("Fern", kitchen, "3", "1");            // wrong name
        Plant pothos = garden.getPlants().get(0);

        ArrayList<Plant> found = garden.search("POT", kitchen, Plant.OVERDUE);

        assertEquals(1, found.size());
        assertSame(pothos, found.get(0));
    }

    // ---------- Watering several plants at once ----------

    @Test
    void waterTodayWatersEveryPickedPlantOnce() {
        Garden garden = makeGarden();
        garden.addPlant("Pothos", garden.getRooms().get(0), "3", "5");
        garden.addPlant("Fern", garden.getRooms().get(1), "2", "5");
        garden.addPlant("Cactus", garden.getRooms().get(1), "30", "5");
        ArrayList<Plant> picked = new ArrayList<Plant>();
        picked.add(garden.getPlants().get(0));
        picked.add(garden.getPlants().get(1));

        assertEquals("", garden.waterToday(picked));

        assertEquals(Plant.OK, garden.getPlants().get(0).getStatus(12));
        assertEquals(Plant.OK, garden.getPlants().get(1).getStatus(12));
        assertEquals(5, garden.getPlants().get(2).getLastWatered()); // Cactus wasn't picked
        assertEquals(5, garden.countEventsByType(CareEvent.WATER)); // 3 from adding + 2 new
    }

    @Test
    void waterTodayWithNoPlantsPickedIsRejected() {
        Garden garden = makeGarden();
        assertNotEquals("", garden.waterToday(new ArrayList<Plant>()));
    }

    @Test
    void waterTodaySkipsPlantsAlreadyWateredToday() {
        Garden garden = makeGarden();
        garden.addPlant("Pothos", garden.getRooms().get(0), "3", "5");
        ArrayList<Plant> picked = new ArrayList<Plant>();
        picked.add(garden.getPlants().get(0));

        assertEquals("", garden.waterToday(picked));
        assertNotEquals("", garden.waterToday(picked)); // a second click the same day is rejected...

        assertEquals(2, garden.countEventsByType(CareEvent.WATER)); // ...so only one new watering is logged
    }
}
