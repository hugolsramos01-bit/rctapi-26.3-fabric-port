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
package com.gitlab.srcmc.rctapi.api.ai.utils;

import com.gitlab.srcmc.rctapi.ModCommon;

/**
 * Simple debug utility.
 * 
 * (Maybe one day use https://gitlab.com/srcjava/jcut, for now to unsafe/untested).
 */
public final class Debug {
    private static int iota; // (guess my fav language ;))

    /**
     * Default debug context.
     */
    public static final int CUSTOM = 1 << (iota++);

    /**
     * Debug context for rct ai choices.
     */
    public static final int AI_CHOICES = 1 << (iota++);

    /**
     * Debug context for detailed pokemon information.
     */
    public static final int POKE_INFO = 1 << (iota++);

    /**
     * Debug context for cobblemon battle contexts.
     */
    public static final int BATTLE_CONTEXTS = 1 << (iota++);

    /**
     * Debug context for showdown battle actions.
     */
    public static final int BATTLE_ACTIONS = 1 << (iota++);

    // active contexts
    private static int context = CUSTOM;

    /**
     * Sets the active debug contexts. Use the binary or-operator ('|') to
     * activate multiple contexts. Provide 0 to disable all debug logging.
     * 
     * @param context Active debug contexts.
     */
    public static void setContexts(int context) {
        Debug.context = context;
    }

    /**
     * Performs the provided action if in the default debug context CUSTOM.
     * 
     * @param action Action to perform.
     * @see also {@link Debug#setContexts(int)}
     */
    public static void log(Action action) {
        log(CUSTOM, action);
    }

    /**
     * Performs the provided action if any of the given debug contexts is active.
     * 
     * @param context Required debug context to perform the action.
     * @param action Action to perform.
     * @see also {@link Debug#setContexts(int)}
     */
    public static void log(int context, Action action) {
        if(isActive(context)) {
            action.perform();
        }
    }

    /**
     * Logs the provided message in the default debug context CUSTOM.
     * 
     * @param format Format string.
     * @param args Format string args.
     * @see also {@link Debug#setContexts(int)}
     */
    public static void log(String format, Object... args) {
        log(CUSTOM, format, args);
    }

    /**
     * Logs the provided message if any of the given debug contexts is active.
     * 
     * @param context Required debug context to log the message.
     * @param format Format string.
     * @param args Format string args.
     * @see also {@link Debug#setContexts(int)}
     */
    public static void log(int context, String format, Object... args) {
        if(isActive(context)) {
            ModCommon.LOG.info(String.format(format, args));
        }
    }

    @FunctionalInterface
    public interface Action {
        void perform();
    }

    private Debug() {
    }

    private static boolean isActive(int context) {
        return (context & Debug.context) != 0;
    }
}
