package devteamsimulation.model.people;

import devteamsimulation.model.work.Backlog;
import devteamsimulation.model.work.Task;
import devteamsimulation.testsupport.FixedRandom;
import devteamsimulation.testsupport.TestContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Manager Tests")
class ManagerTest {
    private static final double DOUBLE_TOLERANCE = 1e-9;

    private Team team;

    private Manager manager;

    private Developer junior; // a Junior Developer delivers 0.8 story points per day (as per the Seniority enum); this is 8 story points over one sprint
    private Developer senior;

    @BeforeEach
    void setUp() {
        Worker.resetIds();
        Task.resetNumbering();

        manager = new Manager("Manager");

        team = new Team(manager);

        junior = new Developer("Junior", Seniority.JUNIOR);
        senior = new Developer("Senior", Seniority.SENIOR);

        team.add(junior);
        team.add(senior);
    }

    @DisplayName("Meetings take a random share of the day")
    @Test
    void meetingsTakeARandomShareOfTheManagersDay() {
        manager.workDay(new TestContext(team, new FixedRandom(FixedRandom.NEVER_RETURN)));

        assertEquals(0.404, manager.getAvailableTime(), DOUBLE_TOLERANCE); // 1 − (0.2 + 0.99 * 0.4) = 0.404
    }

    @DisplayName("An overloaded team member's last not-started Task moves to the least loaded member")
    @Test
    void overloadedMembersLastNotStartedTaskMovesToTheLeastLoaded() {
        Task first = new Task("First", 5);
        Task second = new Task("Second", 5);

        junior.takeOver(first);
        junior.takeOver(second); // 10 story points > 8 story points => overloaded

        manager.workDay(new TestContext(team, new FixedRandom(FixedRandom.NEVER_RETURN)));

        assertEquals(senior, second.getDeveloper());
        assertTrue(senior.getTasks().contains(second));

        assertFalse(junior.getTasks().contains(second));
        assertEquals(junior, first.getDeveloper()); // only one Task moves, the Junior keeps their first Task
    }

    @DisplayName("Team members who are not overloaded keep their Tasks")
    @Test
    void membersWhoAreNotOverloadedKeepTheirTasks() {
        Task task = new Task("Small", 3);

        junior.takeOver(task);
        manager.workDay(new TestContext(team, new FixedRandom(FixedRandom.NEVER_RETURN)));

        assertEquals(junior, task.getDeveloper());
    }

    @Test
    @DisplayName("A sprint review lays off an underperformer, and their replacement inherits their Tasks")
    void sprintReviewLaysOffAnUnderperformerAndTheReplacementInheritsTheirTasks() {
        Developer struggling = new Developer("Struggling", Seniority.JUNIOR, 0.40); // the minimum performance for a Junior is 0.45
        team.add(struggling);

        Task unfinished = new Task("Unfinished", 5);
        struggling.takeOver(unfinished);

        manager.endSprint(team, new Backlog());

        assertFalse(team.getDevelopers().contains(struggling)); // the struggling Junior Developer was laid off
        Developer hire = team.getDevelopers().get(2); // the third Developer is the new hire who replaced the Junior

        assertEquals(Seniority.TRIAL, hire.getSeniority());
        assertEquals(hire, unfinished.getDeveloper()); // the new Developer inherits the Junior's Task

        assertTrue(struggling.getTasks().isEmpty()); // the Task has been unassigned from the laid off Junior Developer
    }
}