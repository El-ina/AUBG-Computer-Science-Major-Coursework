package devteamsimulation.model.people;

import devteamsimulation.model.common.Identifiable;
import devteamsimulation.model.common.RuleViolationException;
import devteamsimulation.model.common.WorkContext;

import java.util.Map;
import java.util.HashMap;

/**
 * An abstract class which describes a worker (a Manager or a TeamMember). Every worker has a unique ID (a class prefix + number, e.g. DEV1),
 * as well as a name. Every worker works through one working day at a time. Tackling one day is one step.
 * Each day starts with the worker having the whole day available for work. As the worker does work, their available time decreases.
 */
public abstract class Worker implements Identifiable {
    private static final Map<String, Integer> NEXT_NUMBERS = new HashMap<>();

    private final String id; // e.g., DEV1; the id contains both the prefix and the number
    private final String name;
    private double availableTime; // the share of the current day in which the worker is free (available for more work)

    /**
     * Creates a new worker with the given name and an ID.
     * The ID is formed from the given prefix and the next available ID number for that class
     * (e.g., if previously there had been DEVs 1, 2, and 3 created, the new DEV will be 4 - id: DEV4).
     *
     * @param prefix the worker's most particular class name (the worker's role in the team, e.g., DEV or QA); must not be null or blank
     * @param name   the worker's name; must not be null or blank
     * @throws IllegalArgumentException if prefix or name are null/blank
     */
    protected Worker(String prefix, String name) {
        if (prefix == null || prefix.isBlank()) {
            throw new IllegalArgumentException("The worker class prefix cannot be blank!");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("The worker's name cannot be blank!");
        }

        this.id = nextId(prefix);
        this.name = name;

        this.availableTime = 1; // a Worker starts with all of their time available
    }

    private static String nextId(String prefix) {
        int number = NEXT_NUMBERS.getOrDefault(prefix, 1); // if the prefix exists in the map, return its value; otherwise return 1
        NEXT_NUMBERS.put(prefix, number + 1); // increment the id for the given class

        return prefix + number; // e.g., DEV1
    }

    @Override
    public String getId() {
        return this.id;
    }

    /**
     * Returns the worker's name.
     *
     * @return the worker's name
     */
    public String getName() {
        return this.name;
    }

    /**
     * Returns the worker's available time as share of the day (a decimal number between 0 and 1)
     *
     * @return the worker's available time as a decimal number between 0.0 (no free time that day) and 1.0 (the whole day is free)
     */
    public double getAvailableTime() {
        return this.availableTime;
    }

    /**
     * Runs one working day for this worker. Firstly, the day is started, and then the worker does their own work.
     *
     * @param context the simulation's current state - its random generator, the team, and the current day
     */
    public final void workDay(WorkContext context) {
        startDay(context);
        doDailyWork(context);
    }

    /**
     * Called at the start of each day. By default, it gives the worker the whole working day as available.
     * The method is meant to be overridden by subclasses should the worker's available time be decremented at the start of the day.
     *
     * @param context the simulation's current state - its random generator, the team, and the current day
     */
    protected void startDay(WorkContext context) {
        this.availableTime = 1;
    }

    /**
     * Carries out the worker's work for one day.
     * Since each worker subclass does work differently, the method is abstract and will be overridden.
     *
     * @param context the simulation's current state - its random generator, the team, and the current day
     */
    protected abstract void doDailyWork(WorkContext context);

    /**
     * Reduces the worker's available time for the day.
     *
     * @param share the amount of time the worker has worked; must be positive and cannot exceed the time the worker already has available
     * @throws IllegalArgumentException if share is not positive or exceeds the worker's already available time
     * @throws RuleViolationException   if share is more than the time available in that worker's workday
     */
    protected void useTime(double share) {
        if (share <= 0) {
            throw new IllegalArgumentException("The time share cannot be negative or zero!"); // this is just a bad argument, so it stays as IllegalArgumentException
        }

        if (share > this.availableTime) {
            throw new RuleViolationException("The time share cannot exceed the worker's available time!");
        }

        this.availableTime -= share;
    }

    /**
     * Restarts the numbering of worker IDs for every role so that the next worker of each role gets ID=1.
     * Used when a new simulation is created.
     */
    public static void resetIds() {
        NEXT_NUMBERS.clear();
    }

    @Override
    public String toString() {
        return String.format("%s %s", this.id, this.name);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Worker other)) {
            return false;
        }

        return this.id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode(); // we use the String's built-in hashcode method as the id is a string
    }
}
