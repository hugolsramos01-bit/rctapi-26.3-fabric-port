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
package com.gitlab.srcmc.rctapi.api.errors;

import java.util.Collections;
import java.util.List;

import org.jetbrains.annotations.NotNull;

/**
 * A general exception that may be thrown by the occurence of {@link RCTError}s.
 */
public class RCTException extends RuntimeException {
    private List<RCTError> errors;

    /**
     * Creates a new {@link RCTError}s exception instance.
     * 
     * @param errors List of {@link RCTError}s that occured.
     */
    public RCTException(@NotNull List<RCTError> errors) {
        this.errors = errors;
    }

    /**
     * Retrieves all {@link RCTError}s that occured.
     * 
     * @return List of {@link RCTError}s that occured.
     */
    @NotNull
    public List<RCTError> getErrors() {
        return Collections.unmodifiableList(this.errors);
    }

    /**
     * Retrieves the first non empty message of an error.
     * 
     * @return Error message.
     */
    @Override
    public String getMessage() {
        for(var error : errors) {
            if(error.message != null && error.message.length() > 0) {
                return error.message;
            }
        }

        return null;
    }

    /**
     * Retrieves the first throwable cause of an error.
     * 
     * @return Throwable cause.
     */
    @Override
    public Throwable getCause() {
        for(var error : errors) {
            if(error.cause != null) {
                return error.cause;
            }
        }

        return null;
    }
}
