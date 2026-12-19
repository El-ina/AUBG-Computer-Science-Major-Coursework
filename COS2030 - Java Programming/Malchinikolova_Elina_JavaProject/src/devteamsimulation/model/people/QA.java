package devteamsimulation.model.people;

import devteamsimulation.model.work.Task;
import devteamsimulation.model.work.TaskStatus;
import devteamsimulation.model.common.WorkContext;

/**
 * A class which describes a QA (a type of team member).
 * The QA prepares test plans and tests their assigned Tasks once they have passed code review.
 * Each day, the QA first tests the Tasks waiting in QA testing and then uses the rest of the day
 * to prepare test plans for upcoming Tasks.
 * A Task cannot be tested without a fully prepared test plan, so the QA spends time on writing plans
 * when needed, in order to test what has been assigned to them.
 */
public class QA extends TeamMember {
    private static final String PREFIX = "QA";

    /**
     * Creates a QA with the given name and seniority level.
     * The prefix is the default one for this class - QA.
     * The performance level is the default one for a team member - 0.75.
     *
     * @param name      the QA's name; must not be null or blank
     * @param seniority the QA's seniority level; must not be null
     * @throws IllegalArgumentException if any of the arguments is invalid
     */
    public QA(String name, Seniority seniority) {
        super(PREFIX, name, seniority);
    }

    /**
     * Creates a QA with the given name, seniority, and performance level.
     * The prefix is the default one for this class - QA.
     *
     * @param name        the QA's name; must not be null or blank
     * @param seniority   the QA's seniority level; must not be null
     * @param performance the QA's initial performance level; must be between 0.0 and 1.0
     * @throws IllegalArgumentException if any of the arguments is invalid
     */
    public QA(String name, Seniority seniority, double performance) {
        super(PREFIX, name, seniority, performance);
    }

    @Override
    public String getRoleName() {
        return "QA";
    }

    /**
     * Does the QA's work for one day.
     * The QA first tests the eligible Tasks to which they have been assigned to and then proceeds with preparing test plans.
     *
     * @param context the simulation's current state - its random generator, the team, and the current day
     */
    @Override
    protected void doDailyWork(WorkContext context) {
        double output = getTodaysOutput();

        output = testTasks(context, output); // Tasks waiting in QA testing come first

        prepareTestPlans(output); // whatever is left goes to plans for upcoming Tasks
    }

    @Override
    protected double loadOf(Task task) {
        return task.getRemainingPlanWork() + task.getTestWorkAhead();
    }

    @Override
    protected boolean isMovable(Task task) {
        return task.getStatus() != TaskStatus.IN_QA_TESTING
                && task.getStatus() != TaskStatus.DONE
                && !task.isTestPlanStarted();
    }

    @Override
    public void takeOver(Task task) {
        task.setQa(this);
        assignTask(task);
    }

    private double testTasks(WorkContext context, double output) {
        for (Task task : getTasks()) {
            if (output <= 0) {
                break;
            }

            if (task.getStatus() != TaskStatus.IN_QA_TESTING) {
                continue;
            }

            output = writePlan(task, output); // a Task cannot be tested without a ready test plan, so the test plan is created here

            if (!task.isTestPlanReady() || output <= 0) {
                continue; // the Task is not ready for QA testing yet
            }

            // the time spent on testing the Task is either what is left from the Task or the time the QA has available from their workday
            double spent = Math.min(output, task.getRemainingTestWork());

            task.test(spent);
            output -= spent;

            if (task.getRemainingTestWork() == 0) {
                giveVerdict(task, context);
            }
        }

        return output;
    }

    private void giveVerdict(Task task, WorkContext context) {
        if (decidesToReturn(task, context)) {
            task.getDeveloper().recordQaReturn();
            task.returnForFixes(); // the Task is sent back to the Developer for bug fixing
        } else {
            task.getDeveloper().recordCompletion();
            task.setStatus(TaskStatus.DONE); // the Task is approved by the QA, therefore it is complete
        }
    }

    private void prepareTestPlans(double output) {
        for (Task task : getTasks()) {
            if (output <= 0) {
                break; // plans are only prepared if the QA has enough time for that
            }

            // plans are only prepared for upcoming Tasks
            if (task.getStatus() == TaskStatus.IN_QA_TESTING || task.getStatus() == TaskStatus.DONE) {
                continue;
            }

            output = writePlan(task, output);
        }
    }

    private double writePlan(Task task, double output) {
        if (task.isTestPlanReady() || output <= 0) {
            return output;
        }

        // the time spent on writing the test plan for the Task is either what is left from the Task's plan or the time the QA has available from their workday
        double spent = Math.min(output, task.getRemainingPlanWork());
        task.prepareTestPlan(spent);

        return output - spent;
    }

    @Override
    public int getCapacity() {
        double capacity = super.getCapacity() / Task.getQaWorkPerStoryPoint();

        return (int) Math.round(capacity);
    }

    @Override
    public double getSprintScore() {
        return getCompletionRate();
    }

    @Override
    public TeamMember createReplacement(String name) {
        return new QA(name, Seniority.TRIAL);
    }

    @Override
    public void joinTeam(Team team) {
        team.add(this);
    }
}