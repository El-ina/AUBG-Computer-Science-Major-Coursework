package devteamsimulation.model.people;

import devteamsimulation.model.work.Task;

/**
 * An interface which describes someone who reviews other team members' code. In this simulation, code reviews are done by Developers.
 * A reviewer has a queue of Tasks waiting for review.
 * Reviewing a Task takes a portion of the reviewer's time for the day. More complex Tasks require more time.
 */
public interface Reviewer {
    /**
     * What share of the workday reviewing one story point takes up. In this case, it is 4%.
     * This means that reviewing one story point takes up 4% of the reviewer's workday.
     */
    double REVIEW_SHARE_PER_POINT = 0.04;

    /**
     * Checks if this Developer can review the given Task.
     * A Developer can take the review if they have no queued reviews or
     * if adding the new Task to their review queue does not exceed their reviewing queue limit of 8 story points.
     *
     * @param task the Task to be added in this Developer's review queue; must not be null
     * @return true if the Developer can take in the Task for review, false otherwise
     * @throws IllegalArgumentException if task is null
     */
    boolean canTakeReview(Task task);

    /**
     * Adds a Task to this Developer's review queue.
     * The Developer reviews the Task on the next workday, if they have time.
     *
     * @param task the Task to be added to this Developer's review queue; must not be null
     * @throws IllegalArgumentException if task is null
     */
    void receiveReview(Task task);

    /**
     * Returns the sum of the story points of the Tasks which wait for this Developer's review.
     *
     * @return the sum of the story points of the Tasks which wait for this Developer's review
     */
    int getPendingReviewPoints();

    /**
     * Returns the portion of the reviewer's workday taken up by reviewing the given Task.
     *
     * @param task the Task to be reviewed
     * @return the portion of the reviewer's workday taken up by reviewing the given Task.
     */
    static double reviewCost(Task task) {
        return task.getStoryPoints() * REVIEW_SHARE_PER_POINT;
    }
}
