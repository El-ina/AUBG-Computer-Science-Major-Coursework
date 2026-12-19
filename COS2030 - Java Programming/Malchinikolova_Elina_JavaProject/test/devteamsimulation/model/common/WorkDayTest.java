package devteamsimulation.model.common;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("WorkDay Tests")
class WorkDayTest {
    private WorkDay lastDayOfSprintOne;

    @BeforeEach
    void setUp() {
        lastDayOfSprintOne = new WorkDay(1, 10);
    }

    @DisplayName("The default is day 1 of sprint 1")
    @Test
    void defaultConstructorStartsOnTheFirstDayOfTheFirstSprint() {
        WorkDay first = new WorkDay();

        assertEquals(1, first.getSprint());
        assertEquals(1, first.getDay());
    }

    @DisplayName("Day 10 is accepted and ends the sprint")
    @Test
    void dayTenIsAcceptedAndEndsTheSprint() {
        assertTrue(lastDayOfSprintOne.isSprintEnd());
    }

    @DisplayName("Day 11 is rejected")
    @Test
    void dayElevenIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new WorkDay(1, 11));
    }

    @DisplayName("Day 0 and sprint 0 are rejected")
    @Test
    void dayZeroAndSprintZeroAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new WorkDay(1, 0));
        assertThrows(IllegalArgumentException.class, () -> new WorkDay(0, 1));
    }

    @DisplayName("next() from a day within a sprint moves one day")
    @Test
    void nextWithinASprintMovesOneDay() {
        WorkDay next = new WorkDay(3, 4).next();

        assertEquals(3, next.getSprint());
        assertEquals(5, next.getDay());

        assertFalse(next.isSprintEnd());
    }

    @DisplayName("next() from day 10 starts the next sprint")
    @Test
    void nextFromDayTenStartsTheNextSprint() {
        WorkDay next = lastDayOfSprintOne.next();

        assertEquals(2, next.getSprint());
        assertEquals(1, next.getDay());
    }

    @DisplayName("next() leaves the original WorkDay object unchanged")
    @Test
    void nextLeavesTheOriginalUnchanged() {
        lastDayOfSprintOne.next();

        assertEquals(1, lastDayOfSprintOne.getSprint());
        assertEquals(10, lastDayOfSprintOne.getDay());
    }
}