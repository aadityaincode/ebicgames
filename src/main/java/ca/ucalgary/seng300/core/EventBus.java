package ca.ucalgary.seng300.core;

import ca.ucalgary.seng300.domain.GameStateUpdate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Primary service for handling events related to GameSessionManager
 */

public class EventBus {
    private static final String ALL_STATUSES = "*";

    private final ConcurrentMap<String, CopyOnWriteArrayList<Consumer<GameStateUpdate>>> subscribersByStatus =
            new ConcurrentHashMap<>();
    private final Set<String> namedSubscribers = ConcurrentHashMap.newKeySet();

    /**
     * Sends an event to be processed by the platform core
     * @param event an instance of GameStateUpdate being used to update the platform core
     */
    public void publish(GameStateUpdate event) {
        if (event == null) {
            return;
        }

        List<Consumer<GameStateUpdate>> handlers = new ArrayList<>();
        CopyOnWriteArrayList<Consumer<GameStateUpdate>> wildcardHandlers = subscribersByStatus.get(ALL_STATUSES);
        if (wildcardHandlers != null) {
            handlers.addAll(wildcardHandlers);
        }

        if (event.status != null) {
            CopyOnWriteArrayList<Consumer<GameStateUpdate>> statusHandlers = subscribersByStatus.get(event.status);
            if (statusHandlers != null) {
                handlers.addAll(statusHandlers);
            }
        }

        Set<Consumer<GameStateUpdate>> delivered =
            Collections.newSetFromMap(new IdentityHashMap<>());
        for (Consumer<GameStateUpdate> handler : handlers) {
            if (!delivered.add(handler)) {
                continue;
            }
            handler.accept(event);
        }

    }

    /**
     * Subscriber method for subscribing to a specified handler
     * @param handler the handler to subscribe to (subject to change)
     */
    public void subscribe(String handler) {
        if (handler == null || handler.isBlank()) {
            return;
        }
        namedSubscribers.add(handler);
    }

    /**
     * Subscribes a handler to all events regardless of status.
     *
     * @param handler the event consumer
     * @return a handle that can be closed to unsubscribe
     */
    public AutoCloseable subscribe(Consumer<GameStateUpdate> handler) {
        return subscribe(ALL_STATUSES, handler);
    }

    /**
     * Subscribes a handler for a specific event status.
     *
     * @param status event status to listen for, or "*" for all statuses
     * @param handler the event consumer
     * @return a handle that can be closed to unsubscribe
     */
    public AutoCloseable subscribe(String status, Consumer<GameStateUpdate> handler) {
        if (handler == null) {
            throw new IllegalArgumentException("handler cannot be null");
        }

        String key = normalizeStatus(status);
        subscribersByStatus
                .computeIfAbsent(key, ignored -> new CopyOnWriteArrayList<>())
                .add(handler);

        return () -> unsubscribe(key, handler);
    }

    /**
     * Returns the number of callback subscribers registered.
     *
     * @return number of callback subscribers
     */
    public int getCallbackSubscriberCount() {
        int count = 0;
        for (CopyOnWriteArrayList<Consumer<GameStateUpdate>> handlers : subscribersByStatus.values()) {
            count += handlers.size();
        }
        return count;
    }

    /**
     * Returns the number of legacy named subscribers registered.
     *
     * @return number of named subscribers
     */
    public int getNamedSubscriberCount() {
        return namedSubscribers.size();
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return ALL_STATUSES;
        }
        return status;
    }

    private void unsubscribe(String key, Consumer<GameStateUpdate> handler) {
        CopyOnWriteArrayList<Consumer<GameStateUpdate>> handlers = subscribersByStatus.get(key);
        if (handlers == null) {
            return;
        }

        handlers.remove(handler);
        if (handlers.isEmpty()) {
            subscribersByStatus.remove(key, handlers);
        }

    }
}
