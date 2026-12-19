package devteamsimulation.model.common;

import devteamsimulation.model.people.Developer;
import devteamsimulation.model.people.Seniority;
import devteamsimulation.model.people.TeamMember;
import devteamsimulation.model.people.Worker;
import devteamsimulation.model.work.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Registry Tests")
class RegistryTest {
    private Registry<Task> tasks;
    private Registry<TeamMember> members;

    @BeforeEach
    void setUp() {
        Task.resetNumbering();
        Worker.resetIds();

        tasks = new Registry<>();
        members = new Registry<>();
    }

    @Test
    @DisplayName("Finds a registered item by its ID")
    void findsARegisteredItemByItsId() {
        Task task = new Task("Login page", 5);
        tasks.add(task);

        assertEquals(task, tasks.find("T1"));
        assertTrue(tasks.contains("T1"));
    }

    @Test
    @DisplayName("An unknown ID gives null")
    void anUnknownIdGivesNull() {
        assertNull(tasks.find("T99"));
    }

    @Test
    @DisplayName("Keeps items in the order they were added")
    void keepsItemsInTheOrderTheyWereAdded() {
        Task first = new Task("First", 3);
        Task second = new Task("Second", 5);

        tasks.add(first);
        tasks.add(second);

        assertEquals(List.of(first, second), tasks.getAll());
    }

    @Test
    @DisplayName("Registering the same ID twice is rejected")
    void registeringTheSameIdTwiceIsRejected() {
        Task task = new Task("Login page", 5);
        tasks.add(task);

        assertThrows(RuleViolationException.class, () -> tasks.add(task));
    }

    @Test
    @DisplayName("Registering null is rejected")
    void registeringNullIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> tasks.add(null));
    }

    @Test
    @DisplayName("Accepts a list of a subtype and skips the items which are already registered")
    void acceptsAListOfASubtypeAndSkipsItemsAlreadyRegistered() {
        Developer first = new Developer("First", Seniority.MID);
        Developer second = new Developer("Second", Seniority.JUNIOR);

        members.add(first);

        List<Developer> developers = List.of(first, second); // a List<Developer> (not List<TeamMember>) because Developer is a subtype of TeamMember
        members.addMissing(developers);

        assertEquals(2, members.size());
        assertEquals(second, members.find("DEV2"));
    }
}