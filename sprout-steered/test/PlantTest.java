import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

// Tests the calculations a Plant does from its own care history (D3, D18).
public class PlantTest {

    // A plant in a Kitchen that needs water every 3 days.
    private Plant makePlant() {
        return new Plant("Pothos", new Room("Kitchen"), 3);
    }

    @Test
    void lastWateredIgnoresAnOlderLog() {
        Plant plant = makePlant();
        plant.addCareEvent(new CareEvent(CareEvent.WATER, 10, ""));
        plant.addCareEvent(new CareEvent(CareEvent.WATER, 2, "logged late"));
        plant.addCareEvent(new CareEvent(CareEvent.FERTILIZE, 11, ""));
        assertEquals(10, plant.getLastWatered());
    }

    @Test
    void statusIsOkThenDueTodayThenOverdue() {
        Plant plant = makePlant();
        plant.addCareEvent(new CareEvent(CareEvent.WATER, 10, ""));
        // Due day = 10 + 3 = 13
        assertEquals(Plant.OK, plant.getStatus(12));
        assertEquals(Plant.DUE_TODAY, plant.getStatus(13));
        assertEquals(Plant.OVERDUE, plant.getStatus(15));
        assertEquals(2, plant.getDaysOverdue(15));
    }

    @Test
    void neverWateredIsDueToday() {
        Plant plant = makePlant();
        assertEquals(Plant.DUE_TODAY, plant.getStatus(12));
        assertEquals(0, plant.getDaysOverdue(12));
    }
}
