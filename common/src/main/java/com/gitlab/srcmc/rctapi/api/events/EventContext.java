/*
 * This file is part of Radical Cobblemon Trainers API.
 * Copyright (c) 2026, HDainester, All rights reserved.
 * 
 * Radical Cobblemon Trainers API can be redistributed and/or modified under the terms of the
 * Mod Community License (MCOML).
 * 
 * In short, you may share or modify the source code as you wish, as long as the
 * work stays under this license, and if you have modified the code, you must:
 * 
 *   (a) state your changes if you don't use an SVC like Git
 *   (b) list the original authors (as listed in the copyright at the top of
 *       this license)
 * 
 * When sharing binaries, you must adhere to a few more rules. Either:
 * 
 *   (a) your derivative work differs by at least 40% from the original or
 *   (b) you have received written permission from all Project Owners
 * 
 * Radical Cobblemon Trainers API is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE. See the MCOML for more details.
 * 
 * You should have received a copy of the MCOML along with Radical Cobblemon Trainers API.
 * If not, see <https://gitlab.com/srcmc/mcoml/-/blob/main/v1/license.txt>.
 */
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
