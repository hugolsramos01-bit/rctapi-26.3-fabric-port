package com.gitlab.srcmc.rctapi.api.ai.utils;

import com.gitlab.srcmc.rctapi.ModCommon;

// Method calls can be easily stripped from bytecode (see https://gitlab.com/srcjava/jcut).
public final class Debug {
    // 0: no logging, 1: log ai choices, 2: log battle contexts, 3: log battle actions
    private final static int LEVEL = 0;

    public static void log(Action action) {
        log(0, action);
    }

    public static void log(int level, Action action) {
        if(LEVEL >= level) {
            action.perform();
        }
    }

    public static void log(String format, Object... args) {
        log(0, format, args);
    }

    public static void log(int level, String format, Object... args) {
        if(LEVEL >= level) {
            ModCommon.LOG.info(String.format(format, args));
        }
    }

    public interface Action {
        void perform();
    }

    private Debug() {
    }
}
