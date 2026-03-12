package com.gitlab.srcmc.rctapi.api.events;

/**
 * Describes the type for an {@link Event}.
 */
public class EventType<T> {
    /**
     * Creates a new {@link Event} with this {@link EventType}.
     * 
     * @param value Event value.
     * @return Created {@link Event}.
     */
    public Event<T> create(T value) {
        return new Event<>(this, value);
    }
}
