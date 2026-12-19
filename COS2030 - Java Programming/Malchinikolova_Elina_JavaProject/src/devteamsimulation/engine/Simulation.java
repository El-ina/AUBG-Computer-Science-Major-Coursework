package devteamsimulation.engine;

import devteamsimulation.model.common.Registry;
import devteamsimulation.model.common.SprintResult;
import devteamsimulation.model.common.WorkContext;
import devteamsimulation.model.common.WorkDay;
import devteamsimulation.model.people.Team;
import devteamsimulation.model.people.TeamMember;
import devteamsimulation.model.people.Worker;
import devteamsimulation.model.work.Backlog;
import devteamsimulation.model.work.Board;
import devteamsimulation.model.work.Task;
import devteamsimulation.model.work.TaskStatus;

import java.util.*;

/**
 * A class which implements the simulation's engine.
 * The engine contains the simulation's Team, Backlog, and the list of Tasks for the current sprint.
 * The engine also contains the simulation's random generator.
 * The engine keeps track of the current workday and ensures that workers do their work during the day.
 */
public class Simulation implements WorkContext {
    private static final Comparator<TeamMember> BEST_PERFORMANCE_FIRST = Comparator.comparingDouble(TeamMember::getPerformance).reversed().thenComparing(TeamMember::getId);

    private final NavigableMap<WorkDay, SprintResult> history = new TreeMap<>();
    private final NavigableSet<TeamMember> ranking = new TreeSet<>(BEST_PERFORMANCE_FIRST);

    private int committedPoints; // the story points planned for the current sprint

    private final Registry<TeamMember> members = new Registry<>(); // every team member who ever joined the team
    private final Registry<Task> tasks = new Registry<>(); // every Task which the team worked on

    private final Team team;
    private final Backlog backlog;
    private final Random random;
    private WorkDay currentDay;

    /**
     * Creates a simulation.
     * The simulation starts on the first day of the first sprint.
     * The first sprint is planned straight away.
     *
     * @param team    the Team to be simulated; must not be null
     * @param backlog the Backlog (unplanned Tasks) to be used in the simulation; must not be null
     * @param seed    the one and only random seed which is used for the whole simulation
     * @throws IllegalArgumentException if team or backlog are null
     */
    public Simulation(Team team, Backlog backlog, long seed) {
        if (team == null) {
            throw new IllegalArgumentException("The Team object for the simulation cannot be null!");
        }

        this.team = team;

        if (backlog == null) {
            throw new IllegalArgumentException("The Backlog object for the simulation cannot be null!");
        }

        this.backlog = backlog;

        this.random = new Random(seed); // this is the random generator used for the whole simulation
        this.currentDay = new WorkDay(); // start the simulation from the first day of the first sprint

        members.addAll(team.getMembers());
        tasks.addAll(backlog.getTasks());

        team.getManager().planSprint(team, backlog); // plan the first sprint before day 1

        committedPoints = sprintPoints();
        rebuildRanking();
    }

    @Override
    public Random getRandom() {
        return this.random;
    }

    @Override
    public Team getTeam() {
        return this.team;
    }

    @Override
    public WorkDay getCurrentDay() {
        return this.currentDay;
    }

    /**
     * Returns the simulation's Backlog (the Tasks which are "waiting" to be planned into a sprint).
     *
     * @return the simulation's Backlog
     */
    public Backlog getBacklog() {
        return this.backlog;
    }

    /**
     * Returns the results of all finished sprints so far, in chronological order.
     *
     * @return a read-only view of the sprint history
     */
    public NavigableMap<WorkDay, SprintResult> getSprintHistory() {
        return Collections.unmodifiableNavigableMap(history); // a read-only view to the history map
    }

    /**
     * Returns the result of the last finished sprint.
     *
     * @return the result of the last finished sprint, or null if there is no sprint finished yet in the simulation
     */
    public SprintResult getLastSprintResult() {
        return history.isEmpty() ? null : history.lastEntry().getValue();
    }

    /**
     * Adds a new Task to the backlog (to be planned for the next sprint).
     * Adds the newly-created Task to the registry so that it can be discovered with "inspect".
     *
     * @param task the new Task; must not be null
     * @throws IllegalArgumentException if task is null
     */
    public void addTask(Task task) {
        backlog.add(task);
        tasks.add(task);
    }

    /**
     * Returns a newly-created snapshot of the current sprint's Tasks Kanban board.
     * The Kanban board contains the Tasks grouped by status (To Do, In Development, etc.).
     *
     * @return a new Board which shows the current distribution of the sprint's Tasks (according to their statuses)
     */
    public Board getBoard() {
        return new Board(team.getSprintTasks());
    }

    /**
     * Returns the team members ranked by performance, with the best performance coming first.
     * Team members with the same performance levels are ordered by ID.
     * The ranking is recreated after every sprint review (when performance changes).
     *
     * @return a read-only view of the ranking
     */
    public NavigableSet<TeamMember> getRanking() {
        return Collections.unmodifiableNavigableSet(ranking);
    }

    /**
     * Runs one working day.
     * Every day, each worker does their normal working day activities.
     * The workers work in the following order: Manager -> Developers -> QAs.
     * This order is guaranteed by the Team's getWorkers() method.
     * On the last day of the sprint, the Manager does a sprint review.
     * After all the workday activities are finished, the simulation moves on to the next day.
     */
    public void runDay() {
        for (Worker worker : team.getWorkers()) {
            worker.workDay(this); // use the simulation's context for the team, the current workday, and the random generator when running this worker's workday
            // the worker can only access what is defined in the interface, not all methods!
        }

        if (currentDay.isSprintEnd()) {
            endSprint();
        }

        currentDay = currentDay.next(); // move on to the next working day
    }

    /**
     * Runs the given number of working days.
     * Sprint reviews happen automatically if the run lasts more than one sprint.
     *
     * @param days the amount of days for which the simulation is run; must be greater than zero
     * @throws IllegalArgumentException if days is negative or zero
     */
    public void run(int days) {
        if (days <= 0) {
            throw new IllegalArgumentException("The simulation runs only for a positive number of days!");
        }

        for (int i = 1; i <= days; i++) {
            runDay();
        }
    }

    /**
     * Runs the simulation for whatever time is needed to reach the end of the current sprint.
     * Sprint review happens automatically when the last day is reached.
     */
    public void run() {
        run(getDaysLeftInSprint());
    }

    /**
     * Finds a team member (Developer or QA) by their ID.
     * The method is able to find both former and current team members.
     *
     * @param id the team member's ID which is used for the lookup
     * @return the team member with the given ID, or null if a team member with this ID was not found
     */
    public TeamMember findTeamMember(String id) {
        return members.find(id);
    }

    /**
     * Checks if a member is still part of the team.
     *
     * @param member the member to be checked
     * @return true if member is part of the team, false if member has been laid off
     */
    public boolean isInTeam(TeamMember member) {
        return team.getMembers().contains(member);
    }

    /**
     * Finds a Task by its ID.
     * The method is able to find finished, in-process, and backlog Tasks.
     *
     * @param id the Task's ID
     * @return the Task with the given ID, or null if a Task with this ID was not found
     */
    public Task findTask(String id) {
        return tasks.find(id);
    }

    private void endSprint() {
        int completed = completedPoints();
        List<TeamMember> before = team.getMembers();

        team.getManager().endSprint(team, backlog);

        List<TeamMember> after = team.getMembers();

        history.put(currentDay, new SprintResult(committedPoints, completed, namesMissingFrom(after, before), namesMissingFrom(before, after)));
        members.addMissing(after);

        committedPoints = sprintPoints();
        rebuildRanking();
    }

    private int sprintPoints() {
        int total = 0;

        for (Task task : team.getSprintTasks()) {
            total += task.getStoryPoints();
        }

        return total;
    }

    private int completedPoints() {
        int total = 0;

        for (Task task : team.getSprintTasks()) {
            if (task.getStatus() == TaskStatus.DONE) {
                total += task.getStoryPoints();
            }
        }

        return total;
    }

    // identifies the team members who are in the second list but not in the first one
    private static List<String> namesMissingFrom(List<TeamMember> others, List<TeamMember> people) {
        Set<TeamMember> lookup = new HashSet<>(others);
        List<String> names = new ArrayList<>();

        for (TeamMember person : people) {
            if (!lookup.contains(person)) {
                names.add(person.getId() + " " + person.getName());
            }
        }

        return names;
    }

    private void rebuildRanking() {
        ranking.clear();
        ranking.addAll(team.getMembers());
    }
}
