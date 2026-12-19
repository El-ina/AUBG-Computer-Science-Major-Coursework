package devteamsimulation.model.common;

/**
 * An interface which describes an object with a unique ID.
 * For example, Tasks and Team members are identifiable and implement this interface.
 */
public interface Identifiable {
    /**
     * Returns the object's unique ID.
     *
     * @return the object's unique ID (e.g., DEV1, QA2, or T3)
     */
    String getId();
}
