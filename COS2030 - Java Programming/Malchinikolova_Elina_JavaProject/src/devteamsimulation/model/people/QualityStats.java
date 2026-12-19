package devteamsimulation.model.people;

/**
 * A class which tracks the quality of a Developer's work.
 * The class tracks how often a Task was submitted for code reviews and how many times it was returned (by either a Developer or a QA).
 * The class also tracks how many Tasks were completed by the Developer.
 */
public class QualityStats {
    private int submissions; // the amount of times Tasks were sent to code review
    private int reviewReturns; // the amount of times code review sent work back
    private int qaReturns; // the amount of times QAs sent work back
    private int completed; // the amount of Tasks that reached Done

    /**
     * Creates a new stats object, with all of the counts set to zero.
     */
    public QualityStats() {
    }

    /**
     * Creates a copy of the given stats object.
     *
     * @param other the stats object to be copied
     */
    public QualityStats(QualityStats other) {
        this.submissions = other.submissions;
        this.reviewReturns = other.reviewReturns;
        this.qaReturns = other.qaReturns;
        this.completed = other.completed;
    }

    /**
     * Records the fact that a Task was submitted for code review.
     */
    public void recordSubmission() {
        submissions++;
    }

    /**
     * Records the fact that a code reviewer rejected the development for the Task.
     */
    public void recordReviewReturn() {
        reviewReturns++;
    }

    /**
     * Records the fact that a QA rejected the development of the Task.
     */
    public void recordQaReturn() {
        qaReturns++;
    }

    /**
     * Records the fact that a Task was completed (it reached Done).
     */
    public void recordCompletion() {
        completed++;
    }

    /**
     * Returns the amount of times Tasks were submitted for code review.
     *
     * @return the amount of times Tasks were submitted for code review
     */
    public int getSubmissions() {
        return submissions;
    }

    /**
     * Returns the amount of times Tasks were rejected in code review.
     *
     * @return the amount of times Tasks were rejected in code review.
     */
    public int getReviewReturns() {
        return reviewReturns;
    }

    /**
     * Returns the amount of times Tasks were rejected in QA review.
     *
     * @return the amount of times Tasks were rejected in QA review.
     */
    public int getQaReturns() {
        return qaReturns;
    }

    /**
     * Returns the amount of completed Tasks.
     *
     * @return the amount of completed Tasks.
     */
    public int getCompleted() {
        return completed;
    }

    /**
     * Returns the share of submissions that were sent back (by either a QA or a reviewing Developer).
     *
     * @return the share of returns per submission (or 0 if there were no submissions)
     */
    public double getReturnRate() {
        return submissions == 0 ? 0.0 : (double) (reviewReturns + qaReturns) / submissions;
    }
}