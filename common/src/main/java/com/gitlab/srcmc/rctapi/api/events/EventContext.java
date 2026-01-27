package com.gitlab.srcmc.rctapi.api.events;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import org.jetbrains.annotations.NotNull;

/**
 * A context to manage {@link EventListener}s.
 */
public class EventContext {
    private static Set<EventListener<?>> EMPTY_SET = new HashSet<>();
    private Map<EventType<?>, Set<EventListener<?>>> listeners = new HashMap<>();

    /**
     * Registers the given {@link EventListener} to this context.
     * 
     * @param type {@link EventType} to register the {@link EventListener} for.
     * @param listener {@link EventListener} to register.
     */
    public <T> void register(@NotNull EventType<T> type, @NotNull EventListener<T> listener) {
        this.listeners.computeIfAbsent(type, t -> new CopyOnWriteArraySet<>()).add(listener);
    }

    /**
     * Unregisters the given {@link EventListener} from this context for all {@link EventType}s.
     * 
     * @param type {@link EventType} the {@link EventListener} was registered for.
     * @param listener {@link EventListener} to register.
     */
    public <T> void unregister(@NotNull EventListener<T> listener) {
        this.listeners.values().forEach(s -> s.remove(listener));
    }

    /**
     * Unregisters the given {@link EventListener} from this context for the given {@link EventType}.
     * 
     * @param type {@link EventType} the {@link EventListener} was registered for.
     * @param listener {@link EventListener} to register.
     */
    public <T> void unregister(@NotNull EventType<T> type, @NotNull EventListener<T> listener) {
        this.listeners.getOrDefault(type, EMPTY_SET).remove(listener);
    }

    /**
     * Fires the given {@link Event} by notifying all interested {@link EventListener}s.
     * 
     * @param event {@link Event} to fire.
     */
    @SuppressWarnings("unchecked")
    public <T> void fire(@NotNull Event<T> event) {
        this.listeners.getOrDefault(event.getType(), EMPTY_SET).forEach(el -> ((EventListener<T>)el).notify(event));
    }
}
