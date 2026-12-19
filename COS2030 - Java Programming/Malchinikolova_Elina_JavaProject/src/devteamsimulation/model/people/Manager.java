package devteamsimulation.model.people;

import devteamsimulation.model.work.Backlog;
import devteamsimulation.model.work.Task;
import devteamsimulation.model.common.WorkContext;

import java.util.Comparator;
import java.util.List;

/**
 * A class which describes a Manager - the worker who leads the team.
 * Every day, part of the Manager's time goes to leadership meetings which do not affect the team directly.
 * During the rest of the workday, the Manager monitors the team's workload and makes adjustments if necessary.
 * At the end of every sprint, the Manager evaluates the team members' performance and plans the Tasks for the next sprint.
 */
public class Manager extends Worker {
    private static final String PREFIX = "MGR";

    private static final double MIN_MEETING_SHARE = 0.2;
    private static final double MAX_MEETING_SHARE = 0.6;
    private static final double REASSIGN_SHARE_PER_POINT = 0.03; // 3% of the workday for every story point of a reassigned Task

    private static final int BIG_TASK_POINTS = 8;
    private static final String[] FIRST_NAMES = {"Maya", "Nikola", "Iva", "Stefan", "Elena", "Georgi", "Daria", "Petar"};
    private static final String[] LAST_NAMES = {"Ivanova", "Petrov", "Dimitrova", "Georgiev", "Koleva", "Nikolov", "Stoyanova", "Todorov"};

    // candidates for taking over a Task - the least loaded members come first; the ID breaks the ties
    private static final Comparator<TeamMember> LEAST_LOADED_FIRST = Comparator.comparingDouble(TeamMember::getRemainingLoad).thenComparing(TeamMember::getId);

    private static final Comparator<TeamMember> MOST_FREE_CAPACITY_FIRST = Comparator.comparingInt(TeamMember::getFreeCapacity).reversed().thenComparing(TeamMember::getId);

    private int hiresSoFar;

    /**
     * Creates a Manager with the given name.
     * The prefix is the default one for this class - MGR.
     *
     * @param name the Manager's name; must not be null or blank
     * @throws IllegalArgumentException if name is null or blank
     */
    public Manager(String name) {
        super(PREFIX, name);
    }

    /**
     * Starts the Manager's day.
     * First, the Manager has their whole day available.
     * After that, a random share of their day (between 20% and 60%) gets dedicated to leadership meetings.
     * The rest of the Manager's workday is spent on the team.
     *
     * @param context the simulation's current state - its random generator, the team, and the current day
     */
    @Override
    protected void startDay(WorkContext context) {
        super.startDay(context); // the Manager starts with their entire day available for work

        // a random amount of the Manager's day goes to meetings
        double meetings = MIN_MEETING_SHARE + context.getRandom().nextDouble() * (MAX_MEETING_SHARE - MIN_MEETING_SHARE);

        // the time for meetings is deducted from the Manager's time available for work
        useTime(meetings);
    }

    /**
     * Does the Manager's team-related work for one day.
     * The Manager checks the team members for overloads and reassigns Tasks to redistribute the workload if needed.
     *
     * @param context the simulation's current state - its random generator, the team, and the current day
     */
    @Override
    protected void doDailyWork(WorkContext context) {
        int daysLeft = context.getDaysLeftInSprint(); // includes today, since the Manager acts before anyone works

        rebalance(context.getTeam().getDevelopers(), daysLeft);
        rebalance(context.getTeam().getQAs(), daysLeft);
    }

    // moves one not-started Task from each overloaded member to the least loaded member of the same role
    private <T extends TeamMember> void rebalance(List<T> members, int daysLeft) {
        for (T member : members) {
            if (!member.isOverloaded(daysLeft)) {
                continue;
            }

            Task task = member.findTaskToHandOver();
            T receiver = leastLoaded(members, member);

            // nothing to move, nobody to take it, or the move would overload the receiver
            if (task == null || receiver == null || !receiver.canTakeOver(task, daysLeft)) {
                continue;
            }

            double cost = task.getStoryPoints() * REASSIGN_SHARE_PER_POINT;

            if (cost > getAvailableTime()) {
                continue; // not enough time for the Manager to do this Task move today
            }

            useTime(cost);
            member.removeTask(task);
            receiver.takeOver(task);
        }
    }

    // the member with the lowest remaining load, other than the excluded one; null if there is none
    private <T extends TeamMember> T leastLoaded(List<T> members, T excluded) {
        T best = null;

        for (T candidate : members) {
            if (candidate.equals(excluded)) {
                continue;
            }

            if (best == null || LEAST_LOADED_FIRST.compare(candidate, best) < 0) {
                best = candidate;
            }
        }

        return best;
    }

    /**
     * Runs the sprint review
     * (the Manager evaluates every team member, promotes those who finished their trial,
     * lays off members whose performance falls below their level's minimum, and
     * hires Trial replacements who inherit the layoffs' unfinished Tasks).
     * During the last day of the sprint, the Manager also clears finished Tasks and plans the next sprint.
     *
     * @param team    the team being reviewed at the end of the sprint
     * @param backlog the Tasks waiting to be planned into the next sprint
     */
    public void endSprint(Team team, Backlog backlog) {
        for (TeamMember member : team.getMembers()) {
            member.evaluate();
            member.advanceTrial();
        }

        for (TeamMember gone : team.removeUnderperformers()) {
            TeamMember hire = gone.createReplacement(nextHireName());

            gone.leaveTeam();
            gone.handOverAllTo(hire);

            hire.joinTeam(team);
        }

        for (TeamMember member : team.getMembers()) {
            member.startNewSprint();
        }

        planSprint(team, backlog);
    }

    /**
     * Runs the sprint planning process
     * (the Manager takes Tasks from the top of the backlog and gives each one to
     * a Developer and a QA with enough free capacity).
     * Tasks of 8 or more story points go to the most senior available members, smaller ones to those with the most free capacity.
     * Planning stops at the first Task that fits nobody.
     *
     * @param team    the team to which new Tasks will be assigned
     * @param backlog the Tasks waiting to be planned into the next sprint
     */
    public void planSprint(Team team, Backlog backlog) {
        while (!backlog.isEmpty()) {
            Task task = backlog.peekNext();
            Developer developer = pickAssignee(team.getDevelopers(), task);
            QA qa = pickAssignee(team.getQAs(), task);

            if (developer == null || qa == null) {
                break; // the Task does not fit anybody - everybody is full and sprint planning may end
            }

            backlog.takeNext();
            developer.takeOver(task);
            qa.takeOver(task);
        }
    }

    private <T extends TeamMember> T pickAssignee(List<T> members, Task task) {
        Comparator<TeamMember> order = task.getStoryPoints() >= BIG_TASK_POINTS ? TeamMember.MOST_SENIOR_FIRST : MOST_FREE_CAPACITY_FIRST;

        T best = null;

        for (T member : members) {
            if (member.getFreeCapacity() < task.getStoryPoints()) {
                continue;
            }

            if (best == null || order.compare(member, best) < 0) {
                best = member;
            }
        }

        return best;
    }

    private String nextHireName() {
        String first = FIRST_NAMES[hiresSoFar % FIRST_NAMES.length]; // ensures that the first name changes with every hire
        String last = LAST_NAMES[(hiresSoFar / FIRST_NAMES.length) % LAST_NAMES.length]; // ensures that the last name changes once all first names are used

        hiresSoFar++;
        return first + " " + last;
    }

}