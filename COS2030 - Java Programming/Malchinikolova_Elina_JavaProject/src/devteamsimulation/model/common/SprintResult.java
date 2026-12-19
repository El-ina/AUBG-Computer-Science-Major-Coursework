package devteamsimulation.model.common;

import java.util.List;

/**
 * A record which represents the outcome of one finished sprint.
 *
 * @param committedPoints the total story points of the Tasks planned for the sprint
 * @param completedPoints the total story points of the Tasks completed within the sprint
 * @param laidOff         a list of the team members laid off in the current sprint, in the format "ID name"
 * @param hired           a list of the team members hired in the current sprint, in the format "ID name"
 */
public record SprintResult(int committedPoints, int completedPoints, List<String> laidOff, List<String> hired) {
    /**
     * Creates a sprint result, in which the lists of laid off and hired team members are
     * copies of the parameters so that the passed in lists do not get changed.
     *
     * @param committedPoints the total story points of the Tasks planned for the sprint
     * @param completedPoints the total story points of the Tasks completed within the sprint
     * @param laidOff         a list of the team members laid off in the current sprint, in the format "ID name"
     * @param hired           a list of the team members hired in the current sprint, in the format "ID name"
     */
    public SprintResult {
        laidOff = List.copyOf(laidOff);
        hired = List.copyOf(hired);
    }

    /**
     * Calculates the share of committed story points that were actually completed within the sprint.
     *
     * @return completed story points / committed story points (both for the sprint described)
     */
    public double successRate() {
        if (committedPoints == 0) {
            return 1;
        }

        return (double) completedPoints / committedPoints;
    }
}