package devteamsimulation.model.common;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A class which keeps track of identifiable items (Tasks and team members).
 * Each ID can be added to the registry only once.
 *
 * @param <T> the type of the item kept; the type must be identifiable (i.e., have an ID)
 */
public class Registry<T extends Identifiable> {
    private final List<T> items = new ArrayList<>(); // keeps the items that were added, in the order in which they were added
    private final Map<String, T> byId = new HashMap<>(); // allows fast lookup by ID

    /**
     * Creates an empty registry.
     */
    public Registry() {
    }

    /**
     * Adds an item to the registry.
     *
     * @param item the item to be added to the registry; must not be null and must not be in the registry
     * @throws IllegalArgumentException if item is null
     * @throws RuleViolationException if item is already in the registry
     */
    public void add(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot add a null item to the registry!");
        }

        if (byId.containsKey(item.getId())) {
            throw new RuleViolationException(item.getId() + " is already in the registry!");
        }

        items.add(item);
        byId.put(item.getId(), item);
    }

    /**
     * Adds every item from the provided collection to the registry.
     *
     * @param newItems the collection of items to be added to the registry; none of the items may be null; none of the items must already be in the registry
     * @throws IllegalArgumentException if an item from the collection is null
     * @throws RuleViolationException if an item from the collection is already in the registry
     */
    public void addAll(Collection<? extends T> newItems) {
        for (T item : newItems) {
            add(item);
        }
    }

    /**
     * Adds those item from the provided collection that are not already in the registry.
     * Items that are already in the registry are skipped.
     *
     * @param newItems the collection of items to be added to the registry; none of the items may be null
     * @throws IllegalArgumentException if an item from the collection is null
     */
    public void addMissing(Collection<? extends T> newItems) {
        for (T item : newItems) {
            if (!contains(item.getId())) {
                add(item);
            }
        }
    }

    /**
     * Finds an item in the registry by its ID.
     *
     * @param id the ID to be looked up
     * @return the item with the given ID, or null if no such item is registered
     */
    public T find(String id) {
        return byId.get(id); // returns null if an item with that id does not exist in the registry
    }

    /**
     * Checks whether an item with that ID exists in the registry.
     *
     * @param id the ID to be looked up
     * @return true if an item with this ID exists, false otherwise
     */
    public boolean contains(String id) {
        return byId.containsKey(id);
    }

    /**
     * Returns a copy of the list containing every item in the registry, in the order in which the items were added.
     *
     * @return a copy of the list containing every item in the registry, in the order in which the items were added
     */
    public List<T> getAll() {
        return List.copyOf(items);
    }

    /**
     * Returns the amount of items currently in the registry.
     *
     * @return the amount of items currently in the registry
     */
    public int size() {
        return items.size();
    }
}
