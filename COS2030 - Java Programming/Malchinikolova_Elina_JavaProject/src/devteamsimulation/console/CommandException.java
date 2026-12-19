package devteamsimulation.console;

/**
 * A type of checked Exception which is thrown when the user's command cannot be executed.
 * For example, if a user inputs a non-existent Task number, this exception is thrown.
 * This exception is caused by a user error, it is caught by the console and the program continues.
 */
public class CommandException extends Exception {
    /**
     * Creates the exception with the given message.
     *
     * @param message the exception message (what validation the user input failed)
     */
    public CommandException(String message) {
        super(message);
    }
}
