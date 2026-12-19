package devteamsimulation.model.people;

import devteamsimulation.model.work.Task;
import devteamsimulation.model.work.TaskStatus;
import devteamsimulation.model.common.WorkContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * An abstract class which describes a team member who works on Tasks - a Developer or a QA.
 * Every team member has a seniority level, which determines their daily output and sprint capacity,
 * a performance score (between 0.0 and 1.0), which the Manager updates at the end of every sprint, and
 * a list of assigned Tasks.
 */
public abstract class TeamMember extends Worker {
    /**
     * The performance score with which every team member starts by default,
     * unless another value is provided in the constructor.
     */
    public static final double INITIAL_PERFORMANCE = 0.75;

    /**
     * Orders team members by seniority - the more senior ones are on top; ties are broken by ID.
     */
    public static final Comparator<TeamMember> MOST_SENIOR_FIRST = Comparator.comparing(TeamMember::getSeniority).reversed().thenComparing(TeamMember::getId);

    private static final double EXPECTED_SCORE = 0.6;
    private static final double CHANGE_RATE = 0.1;
    private static final int TRIAL_SPRINTS = 2;

    private int trialSprintsLeft; // a positive number only for new hires (on Trial)

    private Seniority seniority;
    private double performance;
    private final List<Task> tasks = new ArrayList<>();

    /**
     * Creates a team member with the given ID prefix, name, seniority, and performance level.
     *
     * @param prefix      the class prefix to the team member's ID (e.g., "QA" or "DEV"); must not be null or blank
     * @param name        the team member's name; must not be null or blank
     * @param seniority   the team member's seniority level; must not be null
     * @param performance the team member's performance level; must be between 0.0 and 1.0
     * @throws IllegalArgumentException if any of the arguments is invalid
     */
    protected TeamMember(String prefix, String name, Seniority seniority, double performance) {
        if (seniority == null) {
            throw new IllegalArgumentException("Seniority level cannot be null!");
        }

        if (performance < 0 || performance > 1) {
            throw new IllegalArgumentException("Performance must be between 0 and 1!");
        }

        super(prefix, name);

        this.seniority = seniority;
        this.performance = performance;
        this.trialSprintsLeft = (seniority == Seniority.TRIAL) ? TRIAL_SPRINTS : 0;
    }

    /**
     * Creates a team member with the given ID prefix, name, and seniority.
     * Sets the performance value to the value in the INITIAL_PERFORMANCE constant.
     *
     * @param prefix    the class prefix to the team member's ID (e.g., "QA" or "DEV"); must not be null or blank
     * @param name      the team member's name; must not be null or blank
     * @param seniority the team member's seniority level; must not be null
     * @throws IllegalArgumentException if any of the arguments is invalid
     */
    protected TeamMember(String prefix, String name, Seniority seniority) {
        this(prefix, name, seniority, INITIAL_PERFORMANCE);
    }

    /**
     * Returns the team member's seniority level.
     *
     * @return the team member's seniority level
     */
    public Seniority getSeniority() {
        return this.seniority;
    }

    /**
     * Returns the team member's performance level.
     *
     * @return the team member's performance level
     */
    public double getPerformance() {
        return this.performance;
    }

    /**
     * Returns how many story points the team member can take in one sprint, based on their seniority
     * (i.e., the team member's capacity for that sprint).
     *
     * @return the team member's capacity for the sprint (in story points)
     */
    public int getCapacity() {
        return seniority.getSprintCapacity();
    }

    /**
     * Returns the sum of the story points of all Tasks assigned to the team member
     * (i.e., the team member's workload for that sprint).
     *
     * @return the team member's workload (in story points)
     */
    public int getWorkload() {
        int spSum = 0;

        for (Task t : tasks) {
            spSum += t.getStoryPoints();
        }

        return spSum;
    }

    /**
     * Returns a list with all of the Tasks assigned to the team member. The list returned by this function is a copy
     * of the original one. To change the team member's actual Task list, use assignTask() and removeTask().
     *
     * @return a copy of the team member's list of assigned Tasks
     */
    public List<Task> getTasks() {
        return List.copyOf(tasks);
    }

    /**
     * Assigns a Task to the team member.
     *
     * @param task the Task to be assigned to the team member; must not be null
     * @throws IllegalArgumentException if task is null
     */
    public void assignTask(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("A null Task cannot be assigned!");
        }

        this.tasks.add(task);
    }

    /**
     * Unassigns the team member from the given Task.
     *
     * @param task the Task to be unassigned from the team member; must not be null
     * @throws IllegalArgumentException if task is null
     */
    public void removeTask(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("A null Task cannot be removed!");
        }

        tasks.remove(task);
    }

    /**
     * Changes the team member's seniority level (e.g., when a Trial member earns their permanent seniority level
     * after the trial period)
     *
     * @param seniority the team member's new seniority level; must not be null
     * @throws IllegalArgumentException if seniority is null
     */
    public void setSeniority(Seniority seniority) {
        if (seniority == null) {
            throw new IllegalArgumentException("The new seniority cannot be null!");
        }

        this.seniority = seniority;
    }

    /**
     * Returns how many more story points the team member can take in scope of this sprint.
     *
     * @return the team member's free capacity (their total capacity - their workload)
     */
    public int getFreeCapacity() {
        return getCapacity() - getWorkload();
    }

    /**
     * Returns the share of the team member's story points that reached Done this sprint.
     *
     * @return a value from 0.0 to 1.0; 1.0 if the team member has no Tasks or had all of their Tasks completed
     */
    public double getCompletionRate() {
        int total = 0;
        int done = 0;

        for (Task task : tasks) {
            total += task.getStoryPoints();

            if (task.getStatus() == TaskStatus.DONE) {
                done += task.getStoryPoints();
            }
        }

        // 1 is returned either when there are no Tasks or when all Tasks are completed
        return total == 0 ? 1.0 : (double) done / total;
    }

    /**
     * Updates the team member's performance level based on their sprint score.
     * A sprint score above 0.6 raises the performance level.
     * A lower sprint score lowers the performance level, by at most 0.06.
     */
    public void evaluate() {
        changePerformance((getSprintScore() - EXPECTED_SCORE) * CHANGE_RATE);
    }

    /**
     * Changes the team member's performance value.
     * The method makes sure that the team member's performance is always between 0 and 1.
     *
     * @param delta the change to be applied to the team member's performance score
     */
    public void changePerformance(double delta) {
        double newPerformance = this.performance + delta;

        if (newPerformance < 0) {
            newPerformance = 0;
        } else if (newPerformance > 1) {
            newPerformance = 1;
        }

        this.performance = newPerformance;
    }

    /**
     * Checks whether the team member's performance has fallen below the minimum required for their seniority level.
     * This data is used to determine whether the team member is to be laid off or not.
     *
     * @return true if the team member's performance has fallen below the minimum, false otherwise
     */
    public boolean isBelowMinimum() {
        return this.performance < seniority.getMinimumPerformance();
    }

    /**
     * Returns how many story points the team member can still complete in the current day.
     *
     * @return today's remaining output (in story points)
     */
    protected double getTodaysOutput() {
        return this.getAvailableTime() * seniority.getDailyOutput();
    }

    /**
     * Decides randomly whether a Task is returned for bug fixing.
     * The method is used both by Developer reviewers in code reviews and by QAs in testing sessions.
     * The method considers the Task Developer's seniority when calculating the chance of their work getting returned
     * (more senior members are less likely to have their code rejected).
     *
     * @param task    the Task under consideration for rejection/approval
     * @param context the simulation's current state, which provides the random generator used for the decision
     * @return true if the Task is returned, false otherwise
     */
    protected boolean decidesToReturn(Task task, WorkContext context) {
        double returnChance = task.getDeveloper().getSeniority().getReturnChance();
        return context.getRandom().nextDouble() < returnChance;
    }

    /**
     * Returns the team member's score for this sprint. This score is then used in the sprint review.
     * Each role calculates the sprint score in its own way.
     *
     * @return the team member's sprint score (a decimal number between 0.0 and 1.0 inclusive)
     */
    public abstract double getSprintScore();

    /**
     * Returns how much work this team member still has on the given Task, from their role's point of view.
     *
     * @param task the Task under consideration
     * @return the work left on the Task, in story points
     */
    protected abstract double loadOf(Task task);

    /**
     * Checks whether the given Task can be handed over to someone else.
     * For a Task to be movable, it must not have been started yet from this team member's role's point of view.
     *
     * @param task the Task under consideration
     * @return true if the Task can be moved, false otherwise
     */
    protected abstract boolean isMovable(Task task);

    /**
     * Assigns this team member to the given Task.
     *
     * @param task the Task to be assigned to this team member
     */
    public abstract void takeOver(Task task); // this team member becomes the Task's Developer or QA

    /**
     * Returns the total work this team member still has to do on all of their unfinished Tasks.
     *
     * @return this team member's remaining workload, in story points
     */
    public double getRemainingLoad() {
        double load = 0;

        for (Task task : tasks) {
            if (task.getStatus() != TaskStatus.DONE) {
                load += loadOf(task);
            }
        }

        return load;
    }

    /**
     * Checks whether this team member has more work left than they can finish in the remaining days of the sprint.
     * If that is the case, the team member is considered overloaded.
     *
     * @param daysLeft the working days left in the sprint, including today
     * @return true if the member is overloaded, false otherwise
     */
    public boolean isOverloaded(int daysLeft) {
        return getRemainingLoad() > daysLeft * seniority.getDailyOutput();
    }

    /**
     * Checks whether this team member could take over the given Task and still finish all of their work in the remaining days of the sprint.
     *
     * @param task     the Task to be handed to the team member
     * @param daysLeft the working days left in the sprint, including today
     * @return true if the member can take the Task without being overloaded, false otherwise
     */
    public boolean canTakeOver(Task task, int daysLeft) {
        return getRemainingLoad() + loadOf(task) <= daysLeft * seniority.getDailyOutput();
    }

    /**
     * Counts one more sprint of a Trial team member's trial period.
     * After two sprints on trial, the team member gets a permanent level based on their performance.
     * The method does not change anything for team members who are not on trial.
     */
    public void advanceTrial() {
        if (seniority != Seniority.TRIAL) {
            return;
        }

        trialSprintsLeft--;

        if (trialSprintsLeft == 0) {
            setSeniority(Seniority.fromTrialPerformance(performance));
        }
    }

    /**
     * Finds the Task this team member would hand over if they get overloaded.
     * This is the last Task in their list that has not been started yet.
     *
     * @return the Task this team member would give up on, or null if no Task can be moved from their Task list
     */
    public Task findTaskToHandOver() {
        for (int i = tasks.size() - 1; i >= 0; i--) {
            if (isMovable(tasks.get(i))) {
                return tasks.get(i);
            }
        }

        return null;
    }

    /**
     * Prepares the team member for the new sprint by removing their finished Tasks.
     * Unfinished Tasks stay in the team member's Tasks list and are carried over to the next sprint.
     */
    public void startNewSprint() {
        tasks.removeIf(task -> task.getStatus() == TaskStatus.DONE);
    }

    /**
     * Hands all of the team member's unfinished Tasks to the replacement team member.
     *
     * @param replacement the team member who takes over the current one's Tasks
     */
    public void handOverAllTo(TeamMember replacement) {
        for (Task task : getTasks()) {
            if (task.getStatus() != TaskStatus.DONE) {
                replacement.takeOver(task);
                removeTask(task);
            }
        }
    }

    /**
     * Called when the team member is laid off.
     * Releases everything the laid off team member holds in order for others to take the work.
     * The method does nothing by default.
     */
    public void leaveTeam() {
        // a hook method, only Developer overrides it
    }

    /**
     * Returns the name of the team member's role (e.g., Developer or QA)
     *
     * @return the name of the team member's role
     */
    public abstract String getRoleName();

    /**
     * Creates a new Trial team member with the same type (Developer or QA).
     * This Trial team member replaces the laid off member.
     *
     * @param name the new team member's name
     * @return the new team member (as a TeamMember object)
     */
    public abstract TeamMember createReplacement(String name);

    /**
     * Adds this team member to the given team.
     *
     * @param team the team for this team member to join
     */
    public abstract void joinTeam(Team team);

    @Override
    public String toString() {
        return super.toString() + String.format(" (%s, perf %.2f)", this.seniority, this.performance);
    }
}
