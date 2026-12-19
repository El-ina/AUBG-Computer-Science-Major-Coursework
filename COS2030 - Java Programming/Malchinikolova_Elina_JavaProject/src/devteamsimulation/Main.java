package devteamsimulation;

import devteamsimulation.console.Console;

/**
 * Starts the Scrum team simulation.
 */
public class Main {
    private Main() {
        // this class is not to be instantiated
    }

    /**
     * Starts the Console.
     * The Console keeps running until the user quits it.
     *
     * @param args noop
     */
    public static void main(String[] args) {
        new Console().start();
    }
}
