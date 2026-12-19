package devteamsimulation.model.people;

import devteamsimulation.model.work.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TeamMember Tests")
class TeamMemberTest {
    private static final double DOUBLE_TOLERANCE = 1e-9;

    private Developer junior;

    @BeforeEach
    void setUp() {
        Worker.resetIds();
        Task.resetNumbering();

        junior = new Developer("Junior", Seniority.JUNIOR); // 8 story points sprint capacity
    }

    @DisplayName("Performance stays between 0 and 1")
    @Test
    void performanceStaysBetweenZeroAndOne() {
        junior.changePerformance(1.0);
        assertEquals(1.0, junior.getPerformance(), DOUBLE_TOLERANCE);

        junior.changePerformance(-5.0);
        assertEquals(0.0, junior.getPerformance(), DOUBLE_TOLERANCE);
    }

    @DisplayName("Overload happens when the amount of work left exceeds what the member can do (for the sprint)")
    @Test
    void memberIsOverloadedWhenWorkLeftExceedsWhatTheyCanDo() {
        junior.takeOver(new Task("A", 5));
        junior.takeOver(new Task("B", 5));

        assertTrue(junior.isOverloaded(10)); // 10 days * 0.8 = 8 story points expected to be delivered (10 > 8 => overloaded)
        assertFalse(junior.isOverloaded(13)); // 13 days × 0.8 = 10.4 story points expected to be delivered (10 < 10.4 => not overloaded)
    }

    @DisplayName("A Trial member is promoted after exactly two sprints")
    @Test
    void trialMemberIsPromotedAfterExactlyTwoSprints() {
        Developer hire = new Developer("Hire", Seniority.TRIAL, 0.80);
        hire.advanceTrial();

        assertEquals(Seniority.TRIAL, hire.getSeniority()); // after one sprint, the Trial is still on trial

        hire.advanceTrial();

        assertEquals(Seniority.MID, hire.getSeniority()); // with performance level of 0.80, the new hire is a Mid
    }

    @DisplayName("Trial thresholds decide the permanent seniority level of the new hire")
    @Test
    void trialThresholdsDecideThePermanentLevel() {
        assertEquals(Seniority.SENIOR, Seniority.fromTrialPerformance(0.82));

        assertEquals(Seniority.MID, Seniority.fromTrialPerformance(0.81));
        assertEquals(Seniority.MID, Seniority.fromTrialPerformance(0.76));

        assertEquals(Seniority.JUNIOR, Seniority.fromTrialPerformance(0.75));
    }

    @DisplayName("A good sprint raises performance")
    @Test
    void goodSprintRaisesPerformance() {
        QA qa = new QA("Tester", Seniority.MID);

        qa.evaluate();
        assertEquals(0.79, qa.getPerformance(), DOUBLE_TOLERANCE); // 0.75 + (1.0 − 0.6) * 0.1 = 0.79
    }

    @DisplayName("If performance falls below the minimum for the member's seniority level, then the member is laid off")
    @Test
    void memberBelowTheirLevelsMinimumIsFlaggedForLayoff() {
        Developer struggling = new Developer("Struggling", Seniority.SENIOR, 0.60);

        assertTrue(struggling.isBelowMinimum()); // the minimum performance level for a Senior is 0.65

        assertFalse(junior.isBelowMinimum());
    }

    @DisplayName("QA capacity is counted in Task story points")
    @Test
    void qaCapacityIsCountedInTaskStoryPoints() {
        QA qa = new QA("Tester", Seniority.MID);
        assertEquals(16, qa.getCapacity()); // 12 / 0.75 = 16
    }
}