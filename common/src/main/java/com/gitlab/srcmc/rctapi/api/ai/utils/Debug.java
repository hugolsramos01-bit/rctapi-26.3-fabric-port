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
    private static int context;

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
