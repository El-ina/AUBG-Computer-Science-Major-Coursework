package devteamsimulation.model.common;

/**
 * A type of unchecked RuntimeException which is thrown when the simulation itself breaks its own rules.
 * For example, if a worker spends more time than they have available in the day, this exception is thrown.
 * This exception reveals a bug in the simulation, not a user error.
 */
public class RuleViolationException extends RuntimeException {
    /**
     * Creates the exception with the given message.
     *
     * @param message the exception message (what rule was broken by the simulation)
     */
    public RuleViolationException(String message) {
        super(message);
    }
}
