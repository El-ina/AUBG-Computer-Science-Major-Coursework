package devteamsimulation.model.common;

import devteamsimulation.model.people.Team;

import java.util.Random;

/**
 * An interface which defines what a worker object can see of the simulation's configuration.
 * To complete a workday, the worker needs to access the random generator, the team reference, and the current workday. These data items are all provided as per the interface.
 * The simulation engine itself implements this interface.
 */
public interface WorkContext {
    /**
     * Returns the simulation's random generator.
     *
     * @return the simulation's random generator
     */
    Random getRandom();

    /**
     * Returns the simulation's team.
     *
     * @return the simulation's team
     */
    Team getTeam();

    /**
     * Returns the workday currently running in the simulation.
     *
     * @return the current workday
     */
    WorkDay getCurrentDay();

    /**
     * Returns how many workdays are left in the current sprint. The current day is included too.
     *
     * @return the amount of workdays left in the current sprint (the current day is included)
     */
    default int getDaysLeftInSprint() {
        return WorkDay.DAYS_PER_SPRINT - getCurrentDay().getDay() + 1; // the +1 makes sure today is counted in the days remaining for the sprint
    }
}
