package devteamsimulation.model.work;

import devteamsimulation.model.common.Identifiable;
import devteamsimulation.model.people.Developer;
import devteamsimulation.model.people.QA;

/**
 * A class which describes a Task - a piece of work estimated in story points.
 * A Task is assigned to both a Developer and a QA.
 * A Task moves across the board by changing its statuses (the initial status is To Do and the final status is Done).
 * Tasks are numbered automatically in the order in which they are created (T1, T2, ...).
 */
public class Task implements Identifiable {
    private static final int[] VALID_STORY_POINTS = {1, 2, 3, 5, 8, 13};
    private static final double FIX_EFFORT_SHARE = 0.3; // the fixes for a returned Task are worth 30% of the Task's story points

    private static final double TEST_PLAN_SHARE = 0.25; // creating a test plan for a Task takes 25% of the Task's story points
    private static final double TESTING_SHARE = 0.5; // QA testing a Task takes 50% of the Task's story points

    private static int nextNumber = 1;

    private final int number;
    private final String title;
    private final int storyPoints;
    private TaskStatus status;
    private double remainingWork;

    private double remainingPlanWork; // the work left on creating the Task's test plan
    private double remainingTestWork; // the work left on QA testing of the Task; it is 0 until the Task reaches QA testing

    private Developer developer;
    private QA qa;
    private Developer reviewer;

    /**
     * Creates a new Task.
     * A new Task starts in the To Do status and its remaining work is equal to its story points estimate (it has not been started yet).
     *
     * @param title       the Task's title; must not be null or blank
     * @param storyPoints the Task's estimate; must be 1, 2, 3, 5, 8, or 13
     * @throws IllegalArgumentException if the title is blank or the story points are not valid
     */
    public Task(String title, int storyPoints) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be blank!");
        } else {
            this.title = title;
        }

        this.storyPoints = validStoryPoints(storyPoints);

        if (this.storyPoints == 0) {
            throw new IllegalArgumentException("Story points must be Fibonacci numbers and must not exceed 13! The valid values are: 1, 2, 3, 5, 8, 13");
        }

        this.status = TaskStatus.TO_DO; // a new Task always starts as a To Do
        this.remainingWork = this.storyPoints; // a new Task is not started yet, so the remaining work for it is its story points

        this.remainingPlanWork = this.storyPoints * TEST_PLAN_SHARE; // no test plan has been written yet for a new Task
        this.remainingTestWork = 0; // QA testing work is set when the Task is sent to QA

        this.number = nextNumber;
        nextNumber++;
    }

    private int validStoryPoints(int storyPoints) {
        for (int value : VALID_STORY_POINTS) {
            if (storyPoints == value) {
                return storyPoints;
            }
        }

        return 0; // an attempt to assign invalid story points was detected and the Task is invalidated
    }

    private static double reduce(double current, double points) {
        if (points <= 0) {
            throw new IllegalArgumentException("Cannot do work worth negative or zero amount of story points!");
        }

        return Math.max(0, current - points); // if the remaining work has gone below 0, just return 0
    }

    /**
     * Returns the share of a Task's story points taken by a QA working on it.
     * This QA share consists of test plan creation and one round of testing.
     *
     * @return the QA's work per story point (0.75)
     */
    public static double getQaWorkPerStoryPoint() {
        return TEST_PLAN_SHARE + TESTING_SHARE;
    }

    @Override
    public String getId() {
        return "T" + this.number;
    }

    /**
     * Returns the Task's number.
     *
     * @return the number the Task was given when it was created
     */
    public int getNumber() {
        return this.number;
    }

    /**
     * Returns the Task's title.
     *
     * @return the Task's title
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * Returns the Task's story points estimate.
     *
     * @return the Task's estimate in story points
     */
    public int getStoryPoints() {
        return this.storyPoints;
    }

    /**
     * Returns the Task's current status.
     *
     * @return the Task's status
     */
    public TaskStatus getStatus() {
        return this.status;
    }

    /**
     * Returns the Developer who is assigned to implement this Task, or null if the Task has not been assigned to a Developer for implementation yet.
     *
     * @return the Developer who is assigned to implement this Task, or null if the Task has not been assigned to a Developer for implementation yet
     */
    public Developer getDeveloper() {
        return this.developer;
    }

    /**
     * Returns the QA assigned to test this Task, or null if the Task has not been assigned to a QA for testing yet.
     *
     * @return the QA assigned to test this Task, or null if the Task has not been assigned to a QA for testing yet
     */
    public QA getQa() {
        return this.qa;
    }

    /**
     * Returns the Developer who currently reviews this Task, or null if the Task has not been assigned to a Developer for code review yet.
     *
     * @return the Developer who currently reviews this Task, or null if the Task has not been assigned to a Developer for code review yet
     */
    public Developer getReviewer() {
        return this.reviewer;
    }

    /**
     * Returns how much work is left before the Task can go to code review.
     *
     * @return the Task's remaining work in story points; 0 when development is finished
     */
    public double getRemainingWork() {
        return this.remainingWork;
    }

    /**
     * Returns how much work is left with regard to the creation of the Task's test plan.
     *
     * @return the work left of creating the Task's test plan (in story points); 0 if the plan is ready
     */
    public double getRemainingPlanWork() {
        return this.remainingPlanWork;
    }

    /**
     * Returns how much work is left for QAs to do when testing this Task.
     *
     * @return the QA effort for testing this Task (in story points); 0 if testing has finished or has not started yet
     */
    public double getRemainingTestWork() {
        return this.remainingTestWork;
    }

    /**
     * Returns whether the Task's test plan is fully ready.
     *
     * @return true if the Task's test plan is fully ready, false otherwise
     */
    public boolean isTestPlanReady() {
        return this.remainingPlanWork == 0;
    }

    /**
     * Checks whether any work has been started on the Task's testing plan.
     *
     * @return true if the test plan is underway, false if it has not been started yet
     */
    public boolean isTestPlanStarted() {
        return remainingPlanWork < storyPoints * TEST_PLAN_SHARE; // the test plan is started when some work has been done for it
    }

    /**
     * Returns the testing work still ahead for the Task,
     * The testing work ahead is the remaining work of the current round if the Task is in QA testing,
     * a full round if the Task has not reached QA yet, or 0 if the Task is Done.
     *
     * @return the testing work ahead (in story points)
     */
    public double getTestWorkAhead() {
        if (status == TaskStatus.DONE) {
            return 0; // a Task that is ready has no more testing work associated with it
        }
        if (status == TaskStatus.IN_QA_TESTING) {
            return remainingTestWork;
        }
        return storyPoints * TESTING_SHARE; // the Task is not in QA testing yet, so a full round of testing is expected
    }

    /**
     * Decrements the Task's remaining work amount with the story points the Developer has accomplished.
     * Remaining work never drops below 0.
     *
     * @param points the story points the Developer achieved towards the Task; must be a positive number
     * @throws IllegalArgumentException if points is zero or negative
     */
    public void work(double points) {
        this.remainingWork = reduce(this.remainingWork, points);
    }

    /**
     * Records the QA's work on writing the Task's test plan.
     * The remaining work on writing the test plan never goes below zero.
     *
     * @param points the effort spent working on the Task's test plan; must be greater than zero
     * @throws IllegalArgumentException if points is negative or zero
     */
    public void prepareTestPlan(double points) {
        this.remainingPlanWork = reduce(this.remainingPlanWork, points);
    }

    /**
     * Records the QA's work on testing the Task.
     * The remaining work on testing a Task never goes below zero.
     *
     * @param points the effort spent testing the Task; must be greater than zero
     * @throws IllegalArgumentException if points is negative or zero
     */
    public void test(double points) {
        this.remainingTestWork = reduce(this.remainingTestWork, points);
    }

    /**
     * Sends a Task to QA testing after the Task has passed code review.
     * Previous rounds of QA testing do not affect the current one.
     * Therefore, a Task's QA testing effort always starts at the initial value (50% of the Task's story points).
     */
    public void sendToQa() {
        this.status = TaskStatus.IN_QA_TESTING;
        this.remainingTestWork = this.storyPoints * TESTING_SHARE;
    }

    /**
     * Sends the Task back to In Development after a failed code review or a QA test.
     * This adds effort for fixing (30% of the Task's story points).
     */
    public void returnForFixes() {
        returnForFixes(this.storyPoints * FIX_EFFORT_SHARE);
    }

    /**
     * Sends the Task back to development after a failed code review or QA test.
     *
     * @param effort the extra work in story points; must be a positive number
     * @throws IllegalArgumentException if effort is zero or negative
     */
    public void returnForFixes(double effort) {
        if (effort <= 0) {
            throw new IllegalArgumentException("Cannot do bug fixing worth negative or zero amount of story points!");
        }

        this.remainingWork += effort;
        this.status = TaskStatus.IN_DEVELOPMENT;
    }

    /**
     * Moves the Task to a new status.
     *
     * @param status the new status; must not be null
     * @throws IllegalArgumentException if status is null
     */
    public void setStatus(TaskStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("The new Task status cannot be null!");
        }

        this.status = status;
    }

    /**
     * Assigns the implementation of this Task to a Developer.
     *
     * @param developer the Developer to whom this Task will be assigned for implementation; must not be null
     * @throws IllegalArgumentException if developer is null
     */
    public void setDeveloper(Developer developer) {
        if (developer == null) {
            throw new IllegalArgumentException("The Task's Developer cannot be null!");
        }

        this.developer = developer;
    }

    /**
     * Assigns the QA testing of this Task to a QA.
     *
     * @param qa the QA to whom this Task will be assigned for QA testing; must not be null
     * @throws IllegalArgumentException if qa is null
     */
    public void setQa(QA qa) {
        if (qa == null) {
            throw new IllegalArgumentException("The Task's QA cannot be null!");
        }

        this.qa = qa;
    }

    /**
     * Assigns the code review of this Task to a Developer.
     * When null is passed in as the reviewer, then the Task's reviewer is cleared up.
     *
     * @param reviewer the Developer to whom this Task will be assigned for code review or null if the reviewer is cleared up
     */
    public void setReviewer(Developer reviewer) {
        // no null check, because a Task starts with no reviewer, and also after every code review the reviewer is set back to null

        this.reviewer = reviewer;
    }

    /**
     * Restarts the numbering of Task IDs so that the next Task gets ID=1.
     * Used when a new simulation is created.
     */
    public static void resetNumbering() {
        nextNumber = 1;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Task other)) {
            return false;
        }

        return this.number == other.number;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(this.number);
    }

    @Override
    public String toString() {
        return String.format("%s \"%s\" (%d SP, %s)", this.getId(), this.title, this.storyPoints, this.status.getLabel());
    }
}