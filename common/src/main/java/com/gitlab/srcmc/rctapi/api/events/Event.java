package com.gitlab.srcmc.rctapi.api.events;

import org.jetbrains.annotations.NotNull;

/**
 * A generic event for an arbitrary type.
 */
public class Event<T> {
    private EventType<T> type;
    private T value;

    /**
     * Constructs a new {@link Event} for the given {@link EventType} and value.
     * 
     * @param type {@link EventType} of the {@link Event}.
     * @param value Event value.
     */
    Event(@NotNull EventType<T> type, T value) {
        this.type = type;
        this.value = value;
    }

    /**
     * Retrieves the values passed along with this {@link Event}.
     * 
     * @return Event value.
     */
    public T getValue() {
        return this.value;
    }

    /**
     * Retrieves the {@link EventType} of this {@link Event}.
     * 
     * @return {@link EventType} of this {@link Event}.
     */
    @NotNull
    public EventType<T> getType() {
        return this.type;
    }
}
