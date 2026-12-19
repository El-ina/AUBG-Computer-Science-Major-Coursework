package devteamsimulation.model.people;

import devteamsimulation.model.work.Task;
import devteamsimulation.model.work.TaskStatus;
import devteamsimulation.testsupport.FixedRandom;
import devteamsimulation.testsupport.TestContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Developer Tests")
class DeveloperTest {
    private static final double DOUBLE_TOLERANCE = 1e-9;

    private Team team;

    private Developer author;
    private Developer senior;

    private QA qa;

    @BeforeEach
    void setUp() {
        Worker.resetIds();
        Task.resetNumbering();

        team = new Team(new Manager("Manager"));

        author = new Developer("Author", Seniority.MID); // a Mid Developer delivers 1.2 story points per day (as per the Seniority enum)
        senior = new Developer("Senior", Seniority.SENIOR);

        qa = new QA("Tester", Seniority.MID);

        team.add(author);
        team.add(senior);
        team.add(qa);
    }

    private Task assign(int storyPoints) {
        Task task = new Task("Feature", storyPoints);

        author.takeOver(task);
        qa.takeOver(task);

        return task;
    }

    @DisplayName("Works on their Task considering their daily output")
    @Test
    void developerWorksOnTheirTaskByTheirDailyOutput() {
        Task task = assign(5);

        author.workDay(new TestContext(team, new FixedRandom(FixedRandom.NEVER_RETURN)));

        assertEquals(TaskStatus.IN_DEVELOPMENT, task.getStatus());

        assertEquals(3.8, task.getRemainingWork(), DOUBLE_TOLERANCE); // 5 − 1.2 = 3.8 (the Mid Developer has no other Tasks)
    }

    @DisplayName("A finished Task goes to the most senior other Developer for review")
    @Test
    void finishedTaskGoesToTheMostSeniorOtherDeveloperForReview() {
        Task task = assign(1);

        author.workDay(new TestContext(team, new FixedRandom(FixedRandom.NEVER_RETURN)));

        assertEquals(TaskStatus.IN_CODE_REVIEW, task.getStatus());

        assertEquals(senior, task.getReviewer());

        assertEquals(1, senior.getPendingReviewPoints());
    }

    @DisplayName("Never reviews their own Task")
    @Test
    void developerNeverReviewsTheirOwnTask() {
        Team alone = new Team(new Manager("Manager"));
        Developer onlyDeveloper = new Developer("Alone", Seniority.MID);

        alone.add(onlyDeveloper);

        Task task = new Task("Solo", 1);

        onlyDeveloper.takeOver(task);
        onlyDeveloper.workDay(new TestContext(alone, new FixedRandom(FixedRandom.NEVER_RETURN)));

        assertEquals(TaskStatus.IN_CODE_REVIEW, task.getStatus());
        assertNull(task.getReviewer()); // there is nobody to take the Task for review, so it waits for tomorrow
    }

    @DisplayName("A passed code review sends the Task to QA")
    @Test
    void approvedReviewSendsTheTaskToQa() {
        Task task = assign(1);
        TestContext context = new TestContext(team, new FixedRandom(FixedRandom.NEVER_RETURN));

        author.workDay(context);
        senior.workDay(context);

        assertEquals(TaskStatus.IN_QA_TESTING, task.getStatus());

        assertNull(task.getReviewer());
        assertEquals(0, senior.getPendingReviewPoints());
    }

    @DisplayName("A failed code review sends the Task back with fix effort")
    @Test
    void returnedReviewSendsTheTaskBackWithFixEffort() {
        Task task = assign(1);
        TestContext context = new TestContext(team, new FixedRandom(FixedRandom.ALWAYS_RETURN));

        author.workDay(context);
        senior.workDay(context);

        assertEquals(TaskStatus.IN_DEVELOPMENT, task.getStatus());
        assertEquals(0.3, task.getRemainingWork(), DOUBLE_TOLERANCE); // 0.3 * 1
    }

    @DisplayName("Review cost grows with the Task's size")
    @Test
    void reviewCostGrowsWithTheTaskSize() {
        assertEquals(0.2, Reviewer.reviewCost(new Task("Medium", 5)), DOUBLE_TOLERANCE); // 0.04 * 5 = 0.2
    }
}