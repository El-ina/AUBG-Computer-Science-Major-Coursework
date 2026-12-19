package devteamsimulation.engine;

import devteamsimulation.model.people.TeamMember;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Simulation Tests")
class SimulationTest {
    private static final long SEED = 42;

    private Simulation simulation;

    @BeforeEach
    void setUp() {
        simulation = ScenarioFactory.create("medium", SEED);
    }

    @Test
    @DisplayName("The first sprint is planned at setup")
    void theFirstSprintIsPlannedAtSetup() {
        assertFalse(simulation.getTeam().getSprintTasks().isEmpty());
    }

    @Test
    @DisplayName("Running a sprint records its result and starts the next sprint")
    void runningASprintRecordsItsResultAndStartsTheNextSprint() {
        simulation.run();

        assertEquals(1, simulation.getSprintHistory().size());
        assertEquals(2, simulation.getCurrentDay().getSprint());
        assertEquals(1, simulation.getCurrentDay().getDay());

        assertTrue(simulation.getLastSprintResult().committedPoints() > 0);
    }

    @Test
    @DisplayName("The same seed gives the same run")
    void theSameSeedGivesTheSameRun() {
        simulation.run(30);
        List<Object> firstRun = snapshot(simulation);

        Simulation again = ScenarioFactory.create("medium", SEED);
        again.run(30);

        assertEquals(firstRun, snapshot(again));
    }

    @Test
    @DisplayName("Zero or negative days are rejected")
    void zeroOrNegativeDaysAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> simulation.run(0));
        assertThrows(IllegalArgumentException.class, () -> simulation.run(-3));
    }

    // provides a list of every sprint result and then the ranking
    private static List<Object> snapshot(Simulation simulation) {
        List<Object> state = new ArrayList<>(simulation.getSprintHistory().values());

        for (TeamMember member : simulation.getRanking()) {
            state.add(member.getId() + " " + member.getPerformance());
        }

        return state;
    }
}