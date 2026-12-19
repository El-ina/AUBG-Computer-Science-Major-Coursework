package devteamsimulation.model.work;

/**
 * An enum which outlines the stages a Task moves through.
 */
public enum TaskStatus {
    /**
     * Planned for the sprint, but no work has started.
     */
    TO_DO("To Do"),

    /**
     * A Developer is writing or fixing the code.
     */
    IN_DEVELOPMENT("In Development"),

    /**
     * Waiting for or undergoing code review by another Developer.
     */
    IN_CODE_REVIEW("In Code Review"),

    /**
     * Waiting for or undergoing testing by the assigned QA.
     */
    IN_QA_TESTING("In QA Testing"),

    /**
     * Approved by both code review and QA; the Task is complete.
     */
    DONE("Done");

    private final String label; // the status's display name

    TaskStatus(String label) {
        this.label = label;
    }

    /**
     * Returns the status name shown on the Kanban board and in reports.
     *
     * @return the readable status name, e.g. "In Code Review"
     */
    public String getLabel() {
        return this.label;
    }
}