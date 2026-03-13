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
