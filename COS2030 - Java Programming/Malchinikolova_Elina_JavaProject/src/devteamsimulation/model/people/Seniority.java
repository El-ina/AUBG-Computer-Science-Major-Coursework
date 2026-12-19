package devteamsimulation.model.people;

import devteamsimulation.model.common.WorkDay;

/**
 * An enum which outlines the Seniority levels Developers and QAs have.
 * Every seniority level defines its own daily output (in story points delivered per day),
 * chance of work getting returned in a review, and minimum performance for that Seniority level.
 * Seniority levels also determine a team member's capacity - it is assumed that every day of the sprint,
 * every team member of a given seniority delivers the same amount of work.
 */
public enum Seniority {
    /**
     * Describes a new team member on their two-sprint trial period.
     */
    TRIAL(0.6, 0.4, 0.4),

    /**
     * Describes a Junior team member - the least capable permanent team member.
     */
    JUNIOR(0.8, 0.3, 0.45),

    /**
     * Describes a Mid team member.
     */
    MID(1.2, 0.18, 0.55),

    /**
     * Describes a Senior team member - the most capable permanent team member.
     */
    SENIOR(1.6, 0.08, 0.65);

    private static final double SENIOR_THRESHOLD = 0.82;
    private static final double MID_THRESHOLD = 0.76;

    private final double dailyOutput;
    private final double returnChance;
    private final double minimumPerformance;

    Seniority(double dailyOutput, double returnChance, double minimumPerformance) {
        this.dailyOutput = dailyOutput;
        this.returnChance = returnChance;
        this.minimumPerformance = minimumPerformance;
    }

    /**
     * Returns the daily output (in story points) of the team member.
     *
     * @return the team member's daily output (in story points).
     */
    public double getDailyOutput() {
        return this.dailyOutput;
    }

    /**
     * Returns the chance of the team member getting their work returned in a review.
     *
     * @return the team member's chance of failing a review.
     */
    public double getReturnChance() {
        return this.returnChance;
    }

    /**
     * Returns the minimum performance level a team member must meet in order to not get laid off and keep their seniority.
     *
     * @return the minimum performance level for the team member's seniority.
     */
    public double getMinimumPerformance() {
        return this.minimumPerformance;
    }

    /**
     * Returns the sprint capacity (in story points) for the team member's seniority.
     * It is assumed that all members of a given seniority have the same capacity.
     *
     * @return the sprint capacity (in story points) pertaining to the team member's seniority.
     */
    public int getSprintCapacity() {
        return (int) Math.round(dailyOutput * WorkDay.DAYS_PER_SPRINT);
    }

    /**
     * Returns the seniority level's name with the first letter being uppercase and all the other letters being lowercase
     * (e.g., Senior, Mid, Junior, Trial)
     *
     * @return a user-friendly version of the seniority level's name (first letter - uppercase; the rest - lowercase)
     */
    public String getLabel() {
        return name().charAt(0) + name().substring(1).toLowerCase(); // Turns MID into Mid, SENIOR into Senior, etc.
    }

    /**
     * Decides the permanent seniority level of a team member who has finished their trial period.
     * The decision is made based on the team member's performance
     * (0.82 or more gives Senior, 0.76 or more gives Mid, anything lower gives Junior).
     *
     * @param performance the team member's performance score at the end of their trial period
     * @return the team member's permanent seniority level
     */
    public static Seniority fromTrialPerformance(double performance) {
        if (performance >= SENIOR_THRESHOLD) {
            return SENIOR;
        }

        if (performance >= MID_THRESHOLD) {
            return MID;
        }

        return JUNIOR;
    }
}
