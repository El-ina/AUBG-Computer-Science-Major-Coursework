package devteamsimulation.model.people;

import devteamsimulation.model.work.Task;
import devteamsimulation.model.work.TaskStatus;
import devteamsimulation.testsupport.FixedRandom;
import devteamsimulation.testsupport.TestContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("QA Tests")
class QATest {
    private static final double DOUBLE_TOLERANCE = 1e-9;

    private Team team;
    private Developer developer;
    private QA qa;

    @BeforeEach
    void setUp() {
        Worker.resetIds();
        Task.resetNumbering();

        team = new Team(new Manager("Manager"));

        developer = new Developer("Author", Seniority.MID);
        qa = new QA("Tester", Seniority.MID); // a Mid QA reviews 1.2 story points per day (as per the Seniority enum)

        team.add(developer);
        team.add(qa);
    }

    private Task assign(int storyPoints) {
        Task task = new Task("Feature", storyPoints);

        developer.takeOver(task);
        qa.takeOver(task);

        return task;
    }

    @DisplayName("Writes the missing test plan before testing")
    @Test
    void qaWritesTheMissingPlanBeforeTesting() {
        Task task = assign(5); // test plan = 0.25 * 5 = 1.25; testing efforts = 0.5 * 5 = 2.5

        task.sendToQa();
        qa.workDay(new TestContext(team, new FixedRandom(FixedRandom.NEVER_RETURN)));

        assertEquals(0.05, task.getRemainingPlanWork(), DOUBLE_TOLERANCE); // 1.25 − 1.2 = 0.05
        assertEquals(2.5, task.getRemainingTestWork(), DOUBLE_TOLERANCE);  // testing has not started yet; the test plan is not ready
    }

    @DisplayName("A passed testing round completes the Task")
    @Test
    void approvedTestCompletesTheTask() {
        Task task = assign(1); // creating the test plan (0.25) + testing efforts (0.5) fit in one day
        task.sendToQa();

        qa.workDay(new TestContext(team, new FixedRandom(FixedRandom.NEVER_RETURN)));

        assertEquals(TaskStatus.DONE, task.getStatus());
    }

    @DisplayName("A failed testing round sends the Task back to development")
    @Test
    void failedTestSendsTheTaskBackToDevelopment() {
        Task task = assign(1);

        task.sendToQa();
        qa.workDay(new TestContext(team, new FixedRandom(FixedRandom.ALWAYS_RETURN)));

        assertEquals(TaskStatus.IN_DEVELOPMENT, task.getStatus());
    }

    @DisplayName("Prepares the test plans for the upcoming Tasks when nothing is ready")
    @Test
    void qaPreparesPlansForUpcomingTasksWhenNothingIsReady() {
        Task task = assign(5); // this Task is still in To Do
        qa.workDay(new TestContext(team, new FixedRandom(FixedRandom.NEVER_RETURN)));

        assertEquals(0.05, task.getRemainingPlanWork(), DOUBLE_TOLERANCE);
        assertTrue(task.isTestPlanStarted());
    }
}