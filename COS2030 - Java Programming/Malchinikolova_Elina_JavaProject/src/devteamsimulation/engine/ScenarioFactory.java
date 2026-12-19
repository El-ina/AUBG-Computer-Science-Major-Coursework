package devteamsimulation.engine;

import devteamsimulation.model.people.*;
import devteamsimulation.model.work.Backlog;
import devteamsimulation.model.work.Task;

/**
 * A class which sets up each scenario by creating a team and a backlog of Tasks.
 * There are three scenarios the ScenarioFactory supports - small, medium, and large team.
 * The scenarios differ in size (and seniority) of the team member, as well as in the size of the backlog created.
 * Bigger teams have more members (among which more are seniors), but also bigger backlogs.
 */
public final class ScenarioFactory {
    private static final String[] TASK_TITLES = {
            "Login page",
            "User registration",
            "Password reset",
            "Profile settings",
            "Search bar",
            "Product catalogue",
            "Shopping cart",
            "Checkout flow",
            "Payment integration",
            "Order history",
            "Email notifications",
            "Admin dashboard",
            "Role permissions",
            "Audit log",
            "Dark mode",
            "Accessibility fixes",
            "API rate limiting",
            "Caching layer",
            "Database indexes",
            "Error pages",
            "Logging cleanup",
            "Unit test setup",
            "CI pipeline",
            "Deployment scripts",
            "Localisation",
            "Export to CSV",
            "Import from CSV",
            "Image upload",
            "Comments section",
            "Ratings",
            "Wishlist",
            "Discount codes",
            "Invoice PDF",
            "Session timeout",
            "Two-factor login",
            "Help page"
    };

    private static final int[] TASK_POINTS = {
            5,
            8,
            3,
            5,
            3,
            8,
            8,
            13,
            13,
            5,
            5,
            8,
            5,
            3,
            2,
            3,
            5,
            8,
            3,
            2,
            1,
            3,
            5,
            5,
            8,
            3,
            5,
            5,
            8,
            3,
            5,
            5,
            8,
            2,
            8,
            1
    };

    private ScenarioFactory() {
        // creating objects of this class is unnecessary, so the constructor is made private (inaccessible)
    }

    /**
     * Creates a simulation for the given scenario.
     * Worker IDs and Task numbers are reset so that previous simulations do not affect the current one and test runs are reproducible.
     *
     * @param scenario the type of scenario (small/medium/large)
     * @param seed the seed for the simulation's random number generator
     * @return a new simulation (with the first sprint already planned)
     * @throws IllegalArgumentException if scenario is null or unknown (some string other than small, medium, or large)
     */
    public static Simulation create(String scenario, long seed) {
        if (scenario == null) {
            throw new IllegalArgumentException("The scenario cannot be null!");
        }

        Worker.resetIds();
        Task.resetNumbering();

        return switch (scenario.toLowerCase()) {
            case "small" -> new Simulation(smallTeam(), backlog(60), seed);
            case "medium" -> new Simulation(mediumTeam(), backlog(120), seed);
            case "large" -> new Simulation(largeTeam(), backlog(180), seed);
            default -> throw new IllegalArgumentException("Unknown scenario: " + scenario);
        };
    }

    private static Team smallTeam() {
        Team team = new Team(new Manager("Petya Angelova"));
        team.add(new Developer("Boris Marinov", Seniority.MID));
        team.add(new Developer("Lora Hristova", Seniority.JUNIOR));
        team.add(new QA("Viktor Yordanov", Seniority.MID));

        return team;
    }

    private static Team mediumTeam() {
        Team team = new Team(new Manager("Petya Angelova"));
        team.add(new Developer("Boris Marinov", Seniority.SENIOR));
        team.add(new Developer("Lora Hristova", Seniority.MID));
        team.add(new Developer("Kalin Popov", Seniority.MID));
        team.add(new Developer("Radina Vasileva", Seniority.JUNIOR));
        team.add(new QA("Viktor Yordanov", Seniority.SENIOR));
        team.add(new QA("Desislava Ilieva", Seniority.MID));

        return team;
    }

    private static Team largeTeam() {
        Team team = new Team(new Manager("Petya Angelova"));
        team.add(new Developer("Boris Marinov", Seniority.SENIOR));
        team.add(new Developer("Lora Hristova", Seniority.SENIOR));
        team.add(new Developer("Kalin Popov", Seniority.MID));
        team.add(new Developer("Radina Vasileva", Seniority.MID));
        team.add(new Developer("Emil Kostov", Seniority.JUNIOR));
        team.add(new Developer("Silvia Pavlova", Seniority.JUNIOR));
        team.add(new QA("Viktor Yordanov", Seniority.SENIOR));
        team.add(new QA("Desislava Ilieva", Seniority.MID));
        team.add(new QA("Martin Atanasov", Seniority.MID));

        return team;
    }

    // takes Tasks from the list until the sum of the story points in the backlog reaches the target set as a parameter
    private static Backlog backlog(int targetPoints) {
        Backlog backlog = new Backlog();

        int total = 0;
        for (int i = 0; i < TASK_TITLES.length; i++) {
            if (total >= targetPoints) {
                break;
            }

            backlog.add(new Task(TASK_TITLES[i], TASK_POINTS[i]));
            total += TASK_POINTS[i];
        }

        return backlog;
    }
}