package devteamsimulation.model.work;

import java.util.ArrayList;
import java.util.List;

/**
 * A class which describes the simulation's backlog.
 * The Backlog contains all Tasks which "wait" to be added into a sprint.
 * The Backlog is ordered by priority - the first Task in the Backlog is the first to be taken into the next sprint (FIFO).
 */
public class Backlog {
    private final List<Task> tasks = new ArrayList<>();

    /**
     * Creates an empty Backlog.
     */
    public Backlog() {

    }

    /**
     * Adds a new Task to the end of the Backlog.
     *
     * @param task the Task to be added; must not be null
     * @throws IllegalArgumentException if task is null
     */
    public void add(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Cannot add a non-existent Task to the Backlog!");
        }

        tasks.add(task);
    }

    /**
     * Checks if the Backlog is empty (has no more Tasks in it).
     *
     * @return true if the Backlog is empty, false otherwise
     */
    public boolean isEmpty() {
        return tasks.isEmpty();
    }

    /**
     * Removes the first Task from the Backlog and returns this Task.
     * This takes the most high-priority Task from the Backlog.
     *
     * @return the first Task from the Backlog
     * @throws IllegalStateException if the Backlog is empty (and thus there is no Task in it to be taken)
     */
    public Task takeNext() {
        if (this.isEmpty()) {
            throw new IllegalStateException("There are no more Tasks to take - the Backlog is already empty!");
        }

        return tasks.removeFirst();
    }

    /**
     * Returns the amount of Tasks currently in the Backlog.
     *
     * @return the amount of Tasks currently in the Backlog
     */
    public int getSize() {
        return this.tasks.size();
    }

    /**
     * Returns a copy of the Backlog's list of Tasks.
     *
     * @return a copy of the Backlog's list of Tasks
     */
    public List<Task> getTasks() {
        return List.copyOf(tasks);
    }

    /**
     * Returns the first (the most high-priority) Task in the backlog without removing it.
     *
     * @return the first (the most high-priority) Task in the backlog
     * @throws IllegalStateException if the backlog is empty upon lookup
     */
    public Task peekNext() {
        if (isEmpty()) {
            throw new IllegalStateException("The Backlog is empty!");
        }

        return tasks.getFirst();
    }

    private int sumStoryPoints() {
        int sum = 0;

        for (Task task : tasks) {
            sum += task.getStoryPoints();
        }

        return sum;
    }

    @Override
    public String toString() {
        return String.format("Backlog: %d tasks, %d story points", this.getSize(), this.sumStoryPoints());
    }
}
