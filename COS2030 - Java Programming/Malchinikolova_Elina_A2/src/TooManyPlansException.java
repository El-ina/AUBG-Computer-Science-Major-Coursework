/**
 * A type of Exception that gets thrown when a user tries to add a plan to a family with all plan slots filled up.
 */
public class TooManyPlansException extends Exception {
    private final int maxPlans;

    public TooManyPlansException(int maxPlans) {
        super("A family can have at most " + maxPlans + " plans!"); // uses the parameter from the constructor
        this.maxPlans = maxPlans; // sets the field from the parameter
    }

    public int getMaxPlans() {
        return maxPlans;
    }
}
