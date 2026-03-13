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

/**
 * General error representation.
 */
public class RCTError {
    /**
     * Error message.
     */
    public final String message;

    /**
     * Throwable that caused the error.
     */
    public final Throwable cause;

    /**
     * Creates a new error instance with the given message and no cause.
     * 
     * @param message Error message string.
     * @return New error instance.
     */
    public static RCTError of(String message) {
        return new RCTError(message, null);
    }
    
    /**
     * Creates a new error instance for given cause. The error message is set to the
     * message of the throwable if not null and to null otherwise.
     * 
     * @param cause Throwable that caused this error.
     * @return New error instance.
     */
    public static RCTError of(Throwable cause) {
        return new RCTError(cause != null && cause.getMessage() != null ? cause.getMessage() : null, cause);
    }

    /**
     * Creates a new error instance for the given cause and with the provided message.
     * 
     * @param message Error message string.
     * @param cause Throwable that caused this error.
     * @return New error instance.
     */
    public static RCTError of(String message, Throwable cause) {
        return new RCTError(message, cause);
    }

    private RCTError(String message, Throwable cause) {
        this.message = message;
        this.cause = cause;
    }

    @Override
    public String toString() {
        return this.message != null ? this.message : super.toString();
    }
}
