package devteamsimulation.console;

import devteamsimulation.engine.ScenarioFactory;
import devteamsimulation.engine.Simulation;
import devteamsimulation.model.common.SprintResult;
import devteamsimulation.model.work.Task;
import devteamsimulation.model.people.TeamMember;

import java.util.Arrays;
import java.util.Scanner;

/**
 * A class which describes the text interface of the simulation.
 * The Console reads one command per line, validates it, runs it in the simulation, and prints out a result.
 * Invalid input does not crash the simulation - it instead prints out a user-friendly error message and the simulation continues.
 */
public class Console {
    private static final String MEMBER_ID = "(DEV|QA)\\d+"; // for example, DEV1
    private static final String TASK_ID = "T\\d+"; // for example, T1
    private static final String TITLE = "[A-Za-z0-9 -]{3,40}"; // alphanumeric string which may also contain spaces and hyphens; must be between 3 and 40 characters
    private static final String TEAM_TYPES = "small|medium|large"; // the team sizes that the simulation can create - small, medium, or large

    private static final String WHOLE_NUMBER = "\\d{1,9}";

    private static final String SEED = "-?\\d{1,18}";

    private static final int MAX_DAYS = 100; // a simulation can be run for at most 100 days

    private Simulation simulation;

    /**
     * Creates a Console with no simulation set up yet.
     */
    public Console() {
    }

    /**
     * Reads and runs commands.
     * This process continues until the user either enters "quit" or the input stream ends
     */
    public void start() {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Scrum team simulation. Enter \"help\" to see all supported commands.");
            while (true) {
                System.out.print("> ");

                if (!scanner.hasNextLine()) {
                    // break if the input has ended
                    break;
                }

                String line = scanner.nextLine().trim();

                if (line.isEmpty()) {
                    continue;
                }

                if (line.equalsIgnoreCase("quit")) {
                    // break if the current line literally says "quit"
                    break;
                }

                try {
                    System.out.println(execute(line));
                } catch (CommandException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }
        System.out.println("Goodbye!");
    }

    /**
     * Runs a single command (one line) and returns the appropriate user-facing message.
     *
     * @param line the command the user inputted
     * @return a string which describes the result of the command
     * @throws CommandException if the command is invalid (e.g., malformed, with invalid arguments, or completely unrecognizable)
     */
    public String execute(String line) throws CommandException {
        String[] parts = line.trim().split("\\s+"); // a line is split by whitespaces

        return switch (parts[0].toLowerCase()) {
            case "help" -> Printer.help();
            case "setup" -> setup(parts);
            case "run" -> run(parts);
            case "sprint" -> sprint(parts);
            case "show" -> show(parts);
            case "inspect" -> inspect(parts);
            case "addtask" -> addTask(parts);
            case "report" -> report(parts);
            default -> throw new CommandException("Unknown command \"" + parts[0] + "\". Type \"help\" for the list of supported commands.");
        };
    }

    private String setup(String[] parts) throws CommandException {
        expectArguments(parts, 3, "setup <small|medium|large> <seed>");

        String scenario = parts[1].toLowerCase();
        if (!scenario.matches(TEAM_TYPES)) {
            throw new CommandException("The team size must be small, medium or large.");
        }

        if (!parts[2].matches(SEED)) {
            throw new CommandException("The seed must be a whole number, e.g. 42.");
        }

        simulation = ScenarioFactory.create(scenario, Long.parseLong(parts[2]));

        return "Set up a " + scenario + " team with seed " + parts[2] + ". Sprint 1 is planned.";
    }

    private String run(String[] parts) throws CommandException {
        requireSetup();
        expectArguments(parts, 2, "run <days>");

        if (!parts[1].matches(WHOLE_NUMBER)) {
            throw new CommandException("The amount of days must be a whole number!");
        }

        int days = Integer.parseInt(parts[1]);
        if (days < 1 || days > MAX_DAYS) {
            throw new CommandException("The amount of days must be between 1 and " + MAX_DAYS + ".");
        }

        simulation.run(days);

        return "Ran " + days + " day(s). Next day: " + simulation.getCurrentDay() + ".";
    }

    private String sprint(String[] parts) throws CommandException {
        requireSetup();
        expectArguments(parts, 1, "sprint");

        simulation.run();

        SprintResult result = simulation.getLastSprintResult();

        return String.format("Sprint finished: %d of %d SP completed (%.0f%%). Next: %s.", result.completedPoints(), result.committedPoints(), result.successRate() * 100, simulation.getCurrentDay());
    }

    private String show(String[] parts) throws CommandException {
        requireSetup();
        expectArguments(parts, 2, "show <board|team>");

        return switch (parts[1].toLowerCase()) {
            case "board" -> Printer.board(simulation.getBoard());
            case "team" -> Printer.team(simulation.getTeam());
            default -> throw new CommandException("You can show only the board or the team.");
        };
    }

    private String inspect(String[] parts) throws CommandException {
        requireSetup();
        expectArguments(parts, 2, "inspect <id>");

        String id = parts[1].toUpperCase();

        if (id.matches(MEMBER_ID)) {
            TeamMember member = simulation.findTeamMember(id);

            if (member == null) {
                throw new CommandException("There is no team member " + id + ".");
            }

            return Printer.member(member, simulation.isInTeam(member));
        }

        if (id.matches(TASK_ID)) {
            Task task = simulation.findTask(id);

            if (task == null) {
                throw new CommandException("There is no current or planned Task " + id + ".");
            }

            return Printer.task(task);
        }

        throw new CommandException("An ID looks like DEV2, QA1, or T8.");
    }

    private String addTask(String[] parts) throws CommandException {
        requireSetup();

        if (parts.length < 3) {
            throw new CommandException("Usage: addTask <title> <storyPoints>, e.g. addTask Add Homepage 5");
        }

        String pointsText = parts[parts.length - 1]; // the last part of the command is the Task's story points
        String title = String.join(" ", Arrays.copyOfRange(parts, 1, parts.length - 1)); // everything besides the last part of the command is the Task's title

        if (!title.matches(TITLE)) {
            throw new CommandException("A title has 3 to 40 letters, digits, spaces or hyphens.");
        }

        if (!pointsText.matches(WHOLE_NUMBER)) {
            throw new CommandException("Story points must be a whole number: 1, 2, 3, 5, 8 or 13.");
        }

        try {
            Task task = new Task(title, Integer.parseInt(pointsText));
            simulation.addTask(task);
            return "Added " + task + " to the backlog.";
        } catch (IllegalArgumentException e) {
            throw new CommandException(e.getMessage());
        }
    }

    private String report(String[] parts) throws CommandException {
        requireSetup();
        expectArguments(parts, 2, "report <sprint|ranking|quality>");

        return switch (parts[1].toLowerCase()) {
            case "sprint" -> Printer.sprintReport(simulation.getSprintHistory());
            case "ranking" -> Printer.ranking(simulation.getRanking());
            case "quality" -> Printer.quality(simulation.getTeam().getDevelopers());
            default -> throw new CommandException("You can report on sprint, ranking or quality.");
        };
    }

    private void requireSetup() throws CommandException {
        if (simulation == null) {
            throw new CommandException("No simulation is configured yet! To run a simulation, set one up!");
        }
    }

    private void expectArguments(String[] parts, int count, String usage) throws CommandException {
        if (parts.length != count) {
            throw new CommandException("Proper command usage: " + usage);
        }
    }
}