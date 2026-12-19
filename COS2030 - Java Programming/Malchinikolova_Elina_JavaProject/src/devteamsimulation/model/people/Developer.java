package devteamsimulation.model.people;

import devteamsimulation.model.work.Task;
import devteamsimulation.model.work.TaskStatus;
import devteamsimulation.model.common.WorkContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * A class which describes a Developer (a type of team member).
 * The Developer writes code for their assigned Tasks and reviews other Developers code.
 * Each day, a Developer first does the code reviews waiting for them.
 * After that, the Developer works on their assigned Tasks, with ones that have been started/returned being first.
 * Lastly, the Developer requests code reviews for the Tasks they have finished.
 */
public class Developer extends TeamMember implements Reviewer {
    private static final String PREFIX = "DEV";
    private static final int MAX_PENDING_REVIEW_POINTS = 8; // a Developer can have at most 8 story points queued for review

    private final List<Task> reviewQueue = new ArrayList<>(); // Tasks waiting for the Developer's review

    private QualityStats sprintStats = new QualityStats();
    private final QualityStats totalStats = new QualityStats();

    /**
     * Creates a Developer with the given name and seniority.
     * The prefix is the default one for this class - DEV.
     * The performance level is the default one for a team member - 0.75.
     *
     * @param name      the Developer's name; must not be null or blank
     * @param seniority the Developer's seniority level; must not be null
     * @throws IllegalArgumentException if any of the arguments is invalid
     */
    public Developer(String name, Seniority seniority) {
        super(PREFIX, name, seniority);
    }

    /**
     * Creates a Developer with the given name, seniority, and performance level.
     * The prefix is the default one for this class - DEV.
     *
     * @param name        the Developer's name; must not be null or blank
     * @param seniority   the Developer's seniority level; must not be null
     * @param performance the Developer's initial performance level; must be between a 0.0 and 1.0
     * @throws IllegalArgumentException if any of the arguments is invalid
     */
    public Developer(String name, Seniority seniority, double performance) {
        super(PREFIX, name, seniority, performance);
    }

    @Override
    public String getRoleName() {
        return "Developer";
    }

    @Override
    public int getPendingReviewPoints() {
        int sum = 0;

        for (Task task : reviewQueue) {
            sum += task.getStoryPoints();
        }

        return sum;
    }

    @Override
    public boolean canTakeReview(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Cannot consider a null Task for review!");
        }

        int sumOfReviewPoints = getPendingReviewPoints() + task.getStoryPoints(); // the effort for reviewing when the new Task is considered

        return reviewQueue.isEmpty() || sumOfReviewPoints <= MAX_PENDING_REVIEW_POINTS;
    }

    @Override
    public void receiveReview(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Cannot receive a null Task for review!");
        }

        reviewQueue.add(task);
    }

    /**
     * Does the Developer's work for one day.
     * The Developer first does code reviews and then proceeds with their assigned Tasks.
     *
     * @param context the simulation's current state - its random generator, the team, and the current day
     */
    @Override
    protected void doDailyWork(WorkContext context) {
        doReviews(context);

        double output = getTodaysOutput(); // the reviews have already reduced the Developer's output

        output = workOn(TaskStatus.IN_DEVELOPMENT, output);

        workOn(TaskStatus.TO_DO, output);

        requestReviews(context);
    }

    private void doReviews(WorkContext context) {
        Iterator<Task> it = reviewQueue.iterator();

        while (it.hasNext()) {
            Task task = it.next();
            double cost = Reviewer.reviewCost(task);

            if (cost > getAvailableTime()) {
                continue; // there is not enough time for the Task to be reviewed today
            }

            useTime(cost); // review the Task

            it.remove(); // remove it from the review queue
            task.setReviewer(null); // this Developer is no longer the Task's reviewer

            // return the Task to its Developer for bug fixing
            if (decidesToReturn(task, context)) {
                task.getDeveloper().recordReviewReturn();
                task.returnForFixes();
            }

            // approve the changes for the Task and move it on to QA testing
            else {
                task.sendToQa();
            }
        }
    }

    private double workOn(TaskStatus taskStatus, double output) {
        for (Task task : getTasks()) {
            if (output <= 0) {
                break;
            }

            if (task.getStatus() != taskStatus) {
                continue;
            }

            task.setStatus(TaskStatus.IN_DEVELOPMENT);

            // the effort spent working on the Task is either everything that is left of the Task or everything that the Developer can give for the rest of the day
            // logically, the minimum of these is taken - the Developer cannot work for more than they have capacity for
            double spent = Math.min(output, task.getRemainingWork());

            task.work(spent);
            output -= spent;

            if (task.getRemainingWork() == 0) {
                task.setStatus(TaskStatus.IN_CODE_REVIEW); // if the Task is ready, it goes to Code Review
                recordSubmission();
            }
        }
        return output;
    }

    private void requestReviews(WorkContext context) {
        for (Task task : getTasks()) {
            // if a Task is in Code Review but still has no reviewer, assign a reviewer to it
            if (task.getStatus() == TaskStatus.IN_CODE_REVIEW && task.getReviewer() == null) {
                // the reviewer is chosen among the Team's Developers
                Developer reviewer = findReviewer(task, context.getTeam().getDevelopers());

                if (reviewer != null) {
                    task.setReviewer(reviewer);
                    reviewer.receiveReview(task);
                }
            }
        }
    }

    private Developer findReviewer(Task task, List<Developer> candidates) {
        // this here is the Developer whose day it is; a Developer cannot assign a review to themselves
        ReviewerFilter filter = (candidate, t) -> !candidate.equals(this) && candidate.canTakeReview(t);

        Developer best = null;

        for (Developer candidate : candidates) {
            // if the candidate can take the Task for review and there is either no best or the new candidate is more senior than the current best,
            // a new best candidate for review of the Task has been found
            if (filter.canReview(candidate, task) && (best == null || MOST_SENIOR_FIRST.compare(candidate, best) < 0)) {
                best = candidate;
            }
        }

        return best; // best is null if nobody is available on the current day
    }

    /**
     * Records the fact that a reviewer Developer rejected a Task this Developer worked on.
     * That rejection is recorded in both the sprint stats and in the total stats.
     */
    public void recordReviewReturn() {
        sprintStats.recordReviewReturn();
        totalStats.recordReviewReturn();
    }

    /**
     * Records the fact that a QA rejected a Task this Developer worked on.
     * That rejection is recorded in both the sprint stats and in the total stats.
     */
    public void recordQaReturn() {
        sprintStats.recordQaReturn();
        totalStats.recordQaReturn();
    }

    /**
     * Records the fact that a Task this Developer worked on reached Done.
     * That fact is recorded in both the sprint stats and in the total stats.
     */
    public void recordCompletion() {
        sprintStats.recordCompletion();
        totalStats.recordCompletion();
    }

    private void recordSubmission() {
        sprintStats.recordSubmission();
        totalStats.recordSubmission();
    }

    /**
     * Returns a copy of this Developer's total quality stats (cumulative from all sprints).
     *
     * @return a copy of this Developer's total quality stats (cumulative from all sprints)
     */
    public QualityStats getQualityStats() {
        return new QualityStats(totalStats); // a copy
    }

    @Override
    protected double loadOf(Task task) {
        return task.getRemainingWork();
    }

    @Override
    protected boolean isMovable(Task task) {
        return task.getStatus() == TaskStatus.TO_DO;
    }

    @Override
    public void takeOver(Task task) {
        task.setDeveloper(this);
        assignTask(task);
    }

    @Override
    public double getSprintScore() {
        // the share of this Developer's submissions that were not returned
        double quality = 1.0 - sprintStats.getReturnRate();

        return 0.5 * getCompletionRate() + 0.5 * quality;
    }

    @Override
    public void startNewSprint() {
        super.startNewSprint();

        sprintStats = new QualityStats();
    }

    @Override
    public void leaveTeam() {
        for (Task task : reviewQueue) {
            task.setReviewer(null); // the laid off Developer will obviously not do their assigned code reviews, so free up the Tasks for other reviewers to take
        }

        reviewQueue.clear();
    }

    @Override
    public TeamMember createReplacement(String name) {
        return new Developer(name, Seniority.TRIAL);
    }

    @Override
    public void joinTeam(Team team) {
        team.add(this);
    }
}
