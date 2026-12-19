package devteamsimulation.model.people;

import devteamsimulation.model.common.RuleViolationException;
import devteamsimulation.model.work.Task;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * A class which describes the simulation's team.
 * The team has one Manager, several Developers, and several QAs.
 */
public class Team {
    private final Manager manager;
    private final List<Developer> developers = new ArrayList<>();
    private final List<QA> qas = new ArrayList<>();

    /**
     * Creates a team led by the given Manager.
     * The team starts with no Developers and no QAs.
     *
     * @param manager the team's Manager; must not be null
     * @throws IllegalArgumentException if manager is null
     */
    public Team(Manager manager) {
        if (manager == null) {
            throw new IllegalArgumentException("The team's Manager cannot be a null object!");
        }

        this.manager = manager;
    }

    /**
     * Adds a Developer to the team.
     *
     * @param developer the Developer to be added to the team; must not be null and must not already be in the team
     * @throws IllegalArgumentException if developer is null
     * @throws RuleViolationException   if developer is already in the team
     */
    public void add(Developer developer) {
        if (developer == null) {
            throw new IllegalArgumentException("Cannot add a non-existent Developer to the team!"); // a bad argument, so IllegalArgumentException
        }

        if (developers.contains(developer)) {
            throw new RuleViolationException("Cannot add this developer! He/she already exists in the team!");
        }

        this.developers.add(developer);
    }

    /**
     * Adds a QA to the team.
     *
     * @param qa the QA to be added; must not be null
     * @throws IllegalArgumentException if qa is null
     * @throws RuleViolationException   if qa is already in the team
     */
    public void add(QA qa) {
        if (qa == null) {
            throw new IllegalArgumentException("Cannot add a non-existent QA to the team!"); // a bad argument, so IllegalArgumentException
        }

        if (qas.contains(qa)) {
            throw new RuleViolationException("Cannot add this QA! He/she already exists in the team!");
        }

        this.qas.add(qa);
    }

    /**
     * Returns the team's Manager.
     *
     * @return the team's Manager
     */
    public Manager getManager() {
        return this.manager;
    }

    /**
     * Returns a copy of the team's Developers list.
     * The Developers in the list are ordered according to the order in which they entered the team.
     *
     * @return a copy of the team's Developers list
     */
    public List<Developer> getDevelopers() {
        return List.copyOf(developers);
    }

    /**
     * Returns a copy of the team's QAs list.
     * The QAs in the list are ordered according to the order in which they entered the team.
     *
     * @return a copy of the team's QAs list
     */
    public List<QA> getQAs() {
        return List.copyOf(qas);
    }

    /**
     * Returns a list which contains all Workers in the team.
     * The Workers in the list are ordered according to the order in which they act every day.
     * The Manager comes first.
     * After the Manager come the Developers.
     * After the Developers come the QAs.
     * Both the Developers and the QAs lists are ordered in the way in which these team members entered the team.
     *
     * @return a new list which contains all Workers in the team
     */
    public List<Worker> getWorkers() {
        List<Worker> workers = new ArrayList<>();

        workers.add(manager);
        workers.addAll(developers);
        workers.addAll(qas);

        return workers;
    }

    /**
     * Returns a list which contains all of the team members except the Manager.
     * The Developers come first in the list, then are the QAs.
     *
     * @return a new list which contains the non-Manager team members
     */
    public List<TeamMember> getMembers() {
        List<TeamMember> members = new ArrayList<>();

        members.addAll(developers);
        members.addAll(qas);

        return members;
    }

    /**
     * Returns a list which contains all of the Tasks assigned to Developers from the team.
     *
     * @return a list filled with the Tasks taken this sprint
     */
    public List<Task> getSprintTasks() {
        List<Task> sprintTasks = new ArrayList<>();

        for (Developer developer : developers) {
            sprintTasks.addAll(developer.getTasks());
        }

        return sprintTasks;
    }

    /**
     * Removes every team member whose performance has fallen below the minimum for their seniority level.
     *
     * @return a list of the team members who were laid off
     */
    public List<TeamMember> removeUnderperformers() {
        List<TeamMember> laidOff = new ArrayList<>();

        removeBelowMinimum(developers, laidOff);
        removeBelowMinimum(qas, laidOff);

        return laidOff;
    }

    private <T extends TeamMember> void removeBelowMinimum(List<T> members, List<? super T> laidOff) {
        Iterator<T> it = members.iterator();

        while (it.hasNext()) {
            T member = it.next();

            if (member.isBelowMinimum()) {
                it.remove();
                laidOff.add(member);
            }
        }
    }

    @Override
    public String toString() {
        return String.format("Team (manager: %s): %d developers, %d QAs", manager.getName(), developers.size(), qas.size());
    }
}
