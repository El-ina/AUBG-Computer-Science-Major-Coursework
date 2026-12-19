package devteamsimulation.model.common;

import java.util.Objects;

/**
 * An immutable class which describes a WorkDay - a working day which is a part of a sprint.
 * A WorkDay object identifies both its sprint and the particular day of that sprint it refers to.
 * Since a WorkDay is immutable, its sprint and day values cannot be changed once they are set.
 * Going to the next WorkDay creates a new object referring to either the next day of the current sprint
 * (if there is a next day) or the first day of the next sprint.
 * WorkDay objects are first sorted by sprint, then by day of the sprint.
 */
public final class WorkDay implements Comparable<WorkDay> {
    /**
     * The number of working days in one sprint.
     */
    public static final int DAYS_PER_SPRINT = 10;

    private final int sprint;
    private final int day;

    /**
     * Creates a new WorkDay with the given sprint and day values.
     *
     * @param sprint the number of the sprint the WorkDay refers to; must be a positive non-zero whole number
     * @param day    the day of the sprint the WorkDay refers to; must be a whole number between 1 and 10 (inclusive on both sides)
     * @throws IllegalArgumentException if either sprint or day have invalid values
     */
    public WorkDay(int sprint, int day) {
        if (sprint <= 0) {
            throw new IllegalArgumentException("Invalid sprint number! Sprint numbers go from 1 onwards!");
        }
        this.sprint = sprint;

        if (day <= 0 || day > DAYS_PER_SPRINT) {
            throw new IllegalArgumentException("Invalid day of the sprint! The days of a sprint are numbered from 1 to " + DAYS_PER_SPRINT);
        }
        this.day = day;
    }

    /**
     * Creates a new WorkDay with default values - the first day of the first sprint.
     */
    public WorkDay() {
        this(1, 1); // set the very first day of the very first sprint
    }

    /**
     * Returns the sprint to which the WorkDay refers.
     *
     * @return this WorkDay's sprint
     */
    public int getSprint() {
        return this.sprint;
    }

    /**
     * Returns the day to which the WorkDay refers.
     *
     * @return this WorkDay's day
     */
    public int getDay() {
        return this.day;
    }

    /**
     * Returns true if this WorkDay refers to the last day of its sprint and false otherwise.
     *
     * @return true if this WorkDay is day 10 of its sprint, false otherwise
     */
    public boolean isSprintEnd() {
        return this.day == DAYS_PER_SPRINT;
    }

    /**
     * Returns a new WorkDay object which refers to the next day.
     * The returned object refers to the next day of the current WorkDay's sprint.
     * If the current WorkDay is the last day in its sprint, then the returned object points to the first day of the next sprint.
     *
     * @return a WorkDay object which refers to the next day
     */
    public WorkDay next() {
        if (this.isSprintEnd()) {
            return new WorkDay(this.sprint + 1, 1);
        }

        return new WorkDay(this.sprint, this.day + 1);
    }

    @Override
    public String toString() {
        return String.format("Sprint %d, Day %d", this.sprint, this.day);
    }

    @Override
    public int compareTo(WorkDay other) {
        int bySprint = Integer.compare(this.sprint, other.sprint);

        if (bySprint != 0) {
            return bySprint;
        }

        return Integer.compare(this.day, other.day); // same sprint, so the day decides the difference
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof WorkDay other)) {
            return false;
        }

        return sprint == other.sprint && day == other.day;
    }

    @Override
    public int hashCode() {
        return Objects.hash(sprint, day);
    }
}
