package devteamsimulation.console;

import devteamsimulation.model.common.SprintResult;
import devteamsimulation.model.common.WorkDay;
import devteamsimulation.model.people.*;
import devteamsimulation.model.work.Board;
import devteamsimulation.model.work.Task;
import devteamsimulation.model.work.TaskStatus;

import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;

/**
 * A class which is responsible for building the user-facing text shown by the console.
 * The Printer creates formatted strings for displaying the help table (with all the possible commands), the Kanban board, the team table,
 * as well as the details of one team member/Task.
 */
public final class Printer {
    private static final int COLUMN_WIDTH = 18;

    private static final String CELL = "%-" + COLUMN_WIDTH + "s"; // %-18s - the width of one cell
    private static final String TEAM_ROW = "%-6s %-18s %-10s %-7s %9s %6s%n";
    private static final String DETAIL_ROW = "%-16s %s%n";
    private static final String HELP_ROW = "%-38s %-24s %s%n";
    private static final String SPRINT_ROW = "%-7s %10s %10s %8s  %s%n";
    private static final String RANK_ROW = "%4s  %-6s %-18s %-10s %6s%n";
    private static final String QUALITY_ROW = "%-6s %-18s %9s %11s %10s %11s%n";

    private Printer() {
        // no objects of this class are needed
    }

    /**
     * Creates a formatted String which shows the help table.
     * The help table contains a list of all available commands, what they do, and example for the usage of each command.
     *
     * @return a formatted String which shows the help table
     */
    public static String help() {
        StringBuilder helpOutput = new StringBuilder();

        helpOutput.append(String.format(HELP_ROW, "Command", "Example", "What it does"));
        helpOutput.append(String.format(HELP_ROW, "setup <small|medium|large> <seed>", "setup medium 42", "creates a team and backlog"));
        helpOutput.append(String.format(HELP_ROW, "run <days>", "run 5", "simulates that many working days"));
        helpOutput.append(String.format(HELP_ROW, "sprint", "sprint", "simulates till the end of the sprint"));
        helpOutput.append(String.format(HELP_ROW, "show <board|team>", "show board", "shows the board or the team"));
        helpOutput.append(String.format(HELP_ROW, "inspect <id>", "inspect DEV2", "details of a member or Task"));
        helpOutput.append(String.format(HELP_ROW, "addTask <title> <storyPoints>", "addTask Add Homepage 5", "adds a Task to the backlog"));
        helpOutput.append(String.format(HELP_ROW, "help", "help", "shows this list"));
        helpOutput.append(String.format(HELP_ROW, "report <sprint|ranking|quality>", "report sprint", "shows a statistics report"));
        helpOutput.append(String.format(HELP_ROW, "quit", "quit", "ends the program"));

        return helpOutput.toString();
    }

    /**
     * Creates a formatted String which shows the Kanban board.
     * The Kanban board has a column for each Task status. In each column, the Tasks in the given status are listed.
     * Below each column, the amount of Tasks in that column and the total story points of these Tasks are displayed.
     * Lastly, the bottleneck (the WIP status with the most story points) is identified.
     *
     * @param board the current state of the Kanban board
     * @return a formatted String which shows the current state of the Kanban board
     */
    public static String board(Board board) {
        TaskStatus[] statuses = TaskStatus.values();
        Task[][] columns = new Task[statuses.length][]; // the Kanban board

        // for reference: a column in the Kanban is a row in the two-dimensional array!
        int rows = 0;

        for (int status = 0; status < statuses.length; status++) {
            columns[status] = board.getColumn(statuses[status]); // fills in the Tasks for that Kanban column
            rows = Math.max(rows, columns[status].length); // gets the length of the longest Kanban column
        }

        StringBuilder kanban = new StringBuilder();

        for (TaskStatus status : statuses) {
            kanban.append(String.format(CELL, status.getLabel()));
        }

        kanban.append(String.format("%n")).append("-".repeat(COLUMN_WIDTH * statuses.length)).append(String.format("%n"));

        for (int row = 0; row < rows; row++) {
            for (int status = 0; status < statuses.length; status++) {
                String cell = row < columns[status].length ? cell(columns[status][row]) : "";
                kanban.append(String.format(CELL, cell));
            }

            kanban.append(String.format("%n"));
        }

        kanban.append(String.format("%n"));

        for (TaskStatus status : statuses) {
            kanban.append(String.format(CELL, board.getTaskCount(status) + " Tasks, " + board.getStoryPoints(status) + " SP"));
        }

        TaskStatus bottleneck = board.getBottleneck();
        kanban.append(String.format("%nBottleneck: %s%n", bottleneck == null ? "none" : bottleneck.getLabel()));

        return kanban.toString();
    }

    /**
     * Creates a formatted String which shows the team table.
     * Each row of the Team table shows a worker's ID, name, role, seniority level, workload/capacity (both in story points), and performance.
     *
     * @param team the team for which to create a team table
     * @return a formatted String which shows the given team's team table
     */
    public static String team(Team team) {
        StringBuilder teamTable = new StringBuilder();

        teamTable.append(String.format(TEAM_ROW, "ID", "Name", "Role", "Level", "Load/Cap", "Perf"));

        Manager manager = team.getManager();
        teamTable.append(String.format(TEAM_ROW, manager.getId(), manager.getName(), "Manager", "-", "-", "-"));

        for (TeamMember member : team.getMembers()) {
            teamTable.append(String.format(TEAM_ROW, member.getId(), member.getName(), member.getRoleName(), member.getSeniority().getLabel(), member.getWorkload() + "/" + member.getCapacity(), String.format("%.2f", member.getPerformance())));
        }

        return teamTable.toString();
    }

    /**
     * Creates a formatted String which shows the details for one team member.
     * The details are the team member's ID, name, role, seniority level, workload/capacity (both in story points), and performance.
     * The team member string also includes a formatted list of the Tasks taken by the respective member.
     * For each Task in the list, the Task's id, title, story points, and status are displayed
     *
     * @param member the team member whose details and Tasks will be described
     * @param inTeam true if the member is still in the team, false if they have been laid off
     * @return a formatted String which shows the details of the given team member, as well as their list of Tasks
     */
    public static String member(TeamMember member, boolean inTeam) {
        StringBuilder teamMemberDetails = new StringBuilder();

        teamMemberDetails.append(String.format(DETAIL_ROW, "ID:", member.getId()));
        if (!inTeam) {
            teamMemberDetails.append(String.format(DETAIL_ROW, "Status:", "no longer in the team"));
        }
        teamMemberDetails.append(String.format(DETAIL_ROW, "Name:", member.getName()));
        teamMemberDetails.append(String.format(DETAIL_ROW, "Role:", member.getRoleName()));
        teamMemberDetails.append(String.format(DETAIL_ROW, "Level:", member.getSeniority().getLabel()));
        teamMemberDetails.append(String.format(DETAIL_ROW, "Workload:", member.getWorkload() + " / " + member.getCapacity() + " SP"));
        teamMemberDetails.append(String.format(DETAIL_ROW, "Work left:", String.format("%.1f SP", member.getRemainingLoad())));
        teamMemberDetails.append(String.format(DETAIL_ROW, "Performance:", String.format("%.2f", member.getPerformance())));

        teamMemberDetails.append(String.format("Tasks:%n"));

        for (Task task : member.getTasks()) {
            teamMemberDetails.append(String.format("  %-5s %-22s %3d SP  %s%n", task.getId(), task.getTitle(), task.getStoryPoints(), task.getStatus().getLabel()));
        }

        return teamMemberDetails.toString();
    }

    /**
     * Creates a formatted String which shows the details for one Task.
     * The details of one Task include its ID, title, story points estimate, status, the team members working on it, and the time remaining in each of the Task's aspects.
     * The aspects of a Task are Dev work (the development itself, done by Developers), Plan work (the work on creation of the test plan, done by QAs), and Testing (done by QAs).
     *
     * @param task the Task whose details will be described
     * @return a formatted String which shows the details of the given Task
     */
    public static String task(Task task) {
        StringBuilder taskDetails = new StringBuilder();

        taskDetails.append(String.format(DETAIL_ROW, "ID:", task.getId()));
        taskDetails.append(String.format(DETAIL_ROW, "Title:", task.getTitle()));
        taskDetails.append(String.format(DETAIL_ROW, "Story points:", task.getStoryPoints()));
        taskDetails.append(String.format(DETAIL_ROW, "Status:", task.getStatus().getLabel()));
        taskDetails.append(String.format(DETAIL_ROW, "Developer:", who(task.getDeveloper())));
        taskDetails.append(String.format(DETAIL_ROW, "QA:", who(task.getQa())));
        taskDetails.append(String.format(DETAIL_ROW, "Reviewer:", who(task.getReviewer())));
        taskDetails.append(String.format(DETAIL_ROW, "Dev work left:", String.format("%.1f SP", task.getRemainingWork())));
        taskDetails.append(String.format(DETAIL_ROW, "Plan work left:", String.format("%.1f SP", task.getRemainingPlanWork())));
        taskDetails.append(String.format(DETAIL_ROW, "Testing left:", String.format("%.1f SP", task.getRemainingTestWork())));

        return taskDetails.toString();
    }

    /**
     * Creates a formatted String which shows the sprint report for all sprints finished so far.
     * Every sprint gets one line.
     * The sprint report (i.e., each line) includes the committed and completed story points, the success rate, and the layoffs/hires (if any).
     *
     * @param history the finished sprints
     * @return the sprint report, or an explanatory message if no sprint has finished yet
     */
    public static String sprintReport(NavigableMap<WorkDay, SprintResult> history) {
        if (history.isEmpty()) {
            return "No sprint has finished yet.";
        }

        StringBuilder sprintReport = new StringBuilder();
        sprintReport.append(String.format(SPRINT_ROW, "Sprint", "Committed", "Completed", "Success", "Layoffs / hires"));

        for (Map.Entry<WorkDay, SprintResult> entry : history.entrySet()) {
            SprintResult result = entry.getValue();

            sprintReport.append(String.format(SPRINT_ROW, entry.getKey().getSprint(), result.committedPoints() + " SP", result.completedPoints() + " SP", String.format("%.0f%%", result.successRate() * 100), changes(result)));
        }

        return sprintReport.toString();
    }

    /**
     * Creates a formatted String which shows the performance ranking table.
     * Each team member takes up one row and the best-performing members come first.
     *
     * @param ranking the current ranking of the team members
     * @return a formatted String which shows the performance ranking table
     */
    public static String ranking(NavigableSet<TeamMember> ranking) {
        StringBuilder rankingOutput = new StringBuilder();
        rankingOutput.append(String.format(RANK_ROW, "Rank", "ID", "Name", "Role", "Perf"));

        int rank = 1;

        for (TeamMember member : ranking) {
            rankingOutput.append(String.format(RANK_ROW, rank + ".", member.getId(), member.getName(), member.getRoleName(), String.format("%.2f", member.getPerformance())));

            rank++;
        }

        return rankingOutput.toString();
    }

    /**
     * Creates a formatted String which shows the quality report.
     * Each Developer takes up one row.
     * That row shows how many Tasks the Developer completed, how many times their work was returned by other Developers and QAs,
     * and the total return rate.
     *
     * @param developers the Developers for which the report will be generated
     * @return a formatted String which shows the quality report table
     */
    public static String quality(List<Developer> developers) {
        StringBuilder qualityOutput = new StringBuilder();
        qualityOutput.append(String.format(QUALITY_ROW, "ID", "Name", "Completed", "Review ret.", "QA ret.", "Return rate"));

        for (Developer developer : developers) {
            QualityStats stats = developer.getQualityStats();

            qualityOutput.append(String.format(QUALITY_ROW, developer.getId(), developer.getName(), stats.getCompleted(), stats.getReviewReturns(), stats.getQaReturns(), String.format("%.0f%%", stats.getReturnRate() * 100)));
        }
        return qualityOutput.toString();
    }

    private static String cell(Task task) {
        String owner = task.getDeveloper() == null ? "-" : task.getDeveloper().getId();

        return task.getId() + " " + task.getStoryPoints() + "SP " + owner;
    }

    private static String who(Worker worker) {
        return worker == null ? "-" : worker.getId() + " " + worker.getName();
    }

    private static String changes(SprintResult result) {
        if (result.laidOff().isEmpty()) {
            return "-";
        }

        return "left: " + String.join(", ", result.laidOff()) + "; joined: " + String.join(", ", result.hired());
    }
}