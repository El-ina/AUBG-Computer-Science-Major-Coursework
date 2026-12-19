package devteamsimulation.model.work;

import java.util.List;

/**
 * A class which describes the team's Kanban board of Tasks.
 * The board itself is a two-dimensional jagged array which has one row per status,
 * and each row contains the Tasks for that status.
 * The board is a snapshot and will not update dynamically as Tasks change their statuses.
 */
public class Board {
    private final Task[][] columns;

    /**
     * Builds the board from the given Tasks.
     * Each Task is put in the row representing its current status.
     * In the end, the Kanban array looks like this:
     * columns[0] TO_DO           - [T1, T4, T7]
     * columns[1] IN_DEVELOPMENT  - [T2]
     * columns[2] IN_CODE_REVIEW  - []
     * columns[3] IN_QA_TESTING   - [T3, T5]
     * columns[4] DONE            - [T6]
     * Each row contains the Tasks with the given status.
     * The order of the statuses in the board is determined by the order in which the statuses are defined in the TaskStatus enum.
     *
     * @param tasks the list of Tasks to be included in the Kanban board; neither the list nor any Task in it may be null
     * @throws IllegalArgumentException if the Tasks list or any Task in it is null
     */
    public Board(List<Task> tasks) {
        if (tasks == null) {
            throw new IllegalArgumentException("Cannot add a non-existent Tasks list to the Kanban board!");
        }

        TaskStatus[] statuses = TaskStatus.values(); // get all the possible Task statuses from the TaskStatus enum
        int[] counts = new int[statuses.length]; // an array to keep track of the amount of Tasks at every status

        for (Task task : tasks) {
            if (task == null) {
                throw new IllegalArgumentException("Cannot add a non-existent Task to the Kanban board!");
            }

            // The task statuses' counts follow the order defined in the TaskStatus enum
            // E.g., the To Do status is at index 0, as it is the first element defined in the enum
            // Therefore, to increment the amount of Tasks in the To Do status, the program must increment counts[0]
            // A quick way to get the status' index in the enum is through the .ordinal() method
            counts[task.getStatus().ordinal()]++;
        }

        columns = new Task[statuses.length][]; // the Kanban board has as many rows as there are statuses

        for (int status = 0; status < statuses.length; status++) {
            columns[status] = new Task[counts[status]]; // every row should be able to accommodate the Tasks in its respective status
        }

        int[] indicesForFillingInTasks = new int[statuses.length]; // for every status index, this array contains the next available index in the row for filling in a new Task
        for (Task task : tasks) {
            int statusIndex = task.getStatus().ordinal();

            columns[statusIndex][indicesForFillingInTasks[statusIndex]] = task; // fill in the Task at the current index
            indicesForFillingInTasks[statusIndex]++; // increment the free index for that status
        }
    }

    /**
     * Returns the amount of Tasks there are in the given status.
     *
     * @param status the status whose Tasks will be counted; must not be null
     * @return the amount of Tasks in the given status
     * @throws IllegalArgumentException if status is null
     */
    public int getTaskCount(TaskStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Cannot get the Tasks count for a non-existent status!");
        }

        int statusRowIndex = status.ordinal();

        return columns[statusRowIndex].length;
    }

    /**
     * Returns the total story points of the Tasks in the given status.
     *
     * @param status the status whose Tasks' story points will be summed; must not be null
     * @return the total story points of the Tasks in the given status
     * @throws IllegalArgumentException if status is null
     */
    public int getStoryPoints(TaskStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Cannot get the total story points for a non-existent status!");
        }

        int statusRowIndex = status.ordinal();
        int storyPointsSum = 0;

        for (Task task : columns[statusRowIndex]) {
            storyPointsSum += task.getStoryPoints();
        }

        return storyPointsSum;
    }

    /**
     * Finds the bottleneck status - the WIP status which holds the most story points.
     * To Do and Done cannot be bottlenecks, since Tasks gather there naturally at the start and the end of the sprint
     * (initially, all Tasks are To Do, and finally, all/most Tasks are Done).
     * If two statuses hold the maximum amount of story points, the earlier one is returned.
     *
     * @return the bottleneck status or null if there are no Tasks in progress
     */
    public TaskStatus getBottleneck() {
        TaskStatus bottleneck = null;
        int maxStatusStoryPoints = 0;

        for (TaskStatus status : TaskStatus.values()) {
            if (status != TaskStatus.TO_DO && status != TaskStatus.DONE) {
                int currentStatusStoryPoints = getStoryPoints(status); // getStoryPoints() is the inner for-loop

                if (currentStatusStoryPoints > maxStatusStoryPoints) {
                    maxStatusStoryPoints = currentStatusStoryPoints;
                    bottleneck = status;
                }
            }
        }

        // The To Do and Done statuses are not bottlenecks - it is normal for Tasks to accumulate there (at the start and end day of the sprint)
        // If there are no real bottlenecks, the method returns null so as not to identify a false bottleneck
        return bottleneck;
    }

    /**
     * Returns a copy of the Tasks array for a given status.
     * The array is ordered in the same way the Tasks were added to the Kanban board.
     *
     * @param status the status whose Tasks list will be returned; must not be null
     * @return a copy of the Tasks array for the given status
     * @throws IllegalArgumentException if status is null
     */
    public Task[] getColumn(TaskStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Cannot get the Tasks for a non-existent status!");
        }

        return columns[status.ordinal()].clone();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Kanban Board: ");

        for (TaskStatus status : TaskStatus.values()) {
            sb.append("[ ").append(status.getLabel()).append(" | ").append(getTaskCount(status)).append(" ]").append(" ");
        }

        return sb.toString().trim();
    }
}