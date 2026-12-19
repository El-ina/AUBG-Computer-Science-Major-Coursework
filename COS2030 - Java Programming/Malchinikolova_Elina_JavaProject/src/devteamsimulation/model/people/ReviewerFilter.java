package devteamsimulation.model.people;

import devteamsimulation.model.work.Task;

/**
 * A rule that decides if a Developer can review a given Task.
 * Used with a lambda expression when a Developer looks for a reviewer for their finished Task.
 */
@FunctionalInterface
public interface ReviewerFilter {
    /**
     * Checks whether the given Developer candidate can review the given Task.
     *
     * @param candidate the potential reviewer (a Developer)
     * @param task      the Task to be code reviewed
     * @return true if the candidate can review the Task, false otherwise
     */
    boolean canReview(Developer candidate, Task task);
}
