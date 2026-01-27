package com.gitlab.srcmc.rctapi.api.events;

/**
 * Inteface to handle fired {@link Event}s.
 */
public interface EventListener<T> {
    /**
     * This method is invoked for every fired {@link Event} this listener is interested in.
     * 
     * @param event The {@link Event} that was fired.
     */
    void notify(Event<T> event);
}
