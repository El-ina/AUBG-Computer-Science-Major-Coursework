package devteamsimulation.model.work;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Task Tests")
class TaskTest {
    private static final double DOUBLE_TOLERANCE = 1e-9;

    private Task task;

    @BeforeEach
    void setUp() {
        Task.resetNumbering(); // every test starts from T1
        task = new Task("Login page", 5); // T1
    }

    @DisplayName("A new Task starts in To Do with all of its work left")
    @Test
    void newTaskStartsInToDoWithAllWorkLeft() {
        assertEquals("T1", task.getId());
        assertEquals(TaskStatus.TO_DO, task.getStatus());
        assertEquals(5.0, task.getRemainingWork(), DOUBLE_TOLERANCE);
    }

    @DisplayName("1 (the smallest) and 13 (the largest) story points are accepted")
    @Test
    void smallestAndLargestStoryPointsAreAccepted() {
        assertEquals(1, new Task("Tiny", 1).getStoryPoints());
        assertEquals(13, new Task("Huge", 13).getStoryPoints());
    }

    @DisplayName("Story points other than 1, 2, 3, 5, 8, and 13 are rejected")
    @Test
    void storyPointsOutsideTheScaleAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Task("Bad", 4));
        assertThrows(IllegalArgumentException.class, () -> new Task("Bad", 0));
        assertThrows(IllegalArgumentException.class, () -> new Task("Bad", 21));
    }

    @DisplayName("A blank or missing title is rejected")
    @Test
    void blankOrMissingTitleIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Task("", 3));
        assertThrows(IllegalArgumentException.class, () -> new Task("   ", 3));
        assertThrows(IllegalArgumentException.class, () -> new Task(null, 3));
    }

    @DisplayName("A rejected Task does not use up an ID")
    @Test
    void rejectedTaskDoesNotUseUpAnId() {
        assertThrows(IllegalArgumentException.class, () -> new Task("Bad", 4));
        assertEquals("T2", new Task("Next", 3).getId());
    }

    @DisplayName("Setting a null status is rejected")
    @Test
    void settingANullStatusIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> task.setStatus(null));
    }

    @DisplayName("Remaining work never drops below zero")
    @Test
    void workNeverDropsBelowZero() {
        task.work(8);

        assertEquals(0.0, task.getRemainingWork(), DOUBLE_TOLERANCE);
    }

    @DisplayName("Zero or negative work is rejected")
    @Test
    void zeroOrNegativeWorkIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> task.work(0));
        assertThrows(IllegalArgumentException.class, () -> task.work(-1));
    }

    @DisplayName("Sending a Task to QA starts a full round of testing")
    @Test
    void sendingToQaStartsAFullRoundOfTesting() {
        task.sendToQa();

        assertEquals(TaskStatus.IN_QA_TESTING, task.getStatus());
        assertEquals(2.5, task.getRemainingTestWork(), DOUBLE_TOLERANCE); // 0.5 * 5 = 2.5
    }

    @DisplayName("A returned Task goes back to development with 30% more work")
    @Test
    void returnedTaskGoesBackToDevelopmentWithThirtyPercentMore() {
        task.work(5);
        task.sendToQa();
        task.returnForFixes();

        assertEquals(TaskStatus.IN_DEVELOPMENT, task.getStatus());
        assertEquals(1.5, task.getRemainingWork(), DOUBLE_TOLERANCE); // 0.3 * 5 = 1.5
    }

    @DisplayName("Tasks with the same ID are equal and count once in a set")
    @Test
    void tasksWithTheSameIdAreEqualAndCountOnceInASet() {
        Task.resetNumbering();

        Task sameId = new Task("A different Task", 8); // also T1

        assertEquals(task, sameId);
        assertEquals(task.hashCode(), sameId.hashCode());

        Set<Task> set = new HashSet<>();

        set.add(task);
        set.add(sameId);

        assertEquals(1, set.size()); // objects with the same hashcode fall into the same bucket
    }

    @DisplayName("Tasks with different IDs are not equal")
    @Test
    void tasksWithDifferentIdsAreNotEqual() {
        Task other = new Task("Login page", 5); // the same title and story points as the original Task, but a different ID (T2)

        assertNotEquals(task, other);
    }
}