package com.gitlab.srcmc.rctapi.api.util;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class Tasks {
    private final Queue<Runnable> runnables = new ConcurrentLinkedQueue<>();

    public void register(Runnable r) {
        this.runnables.offer(r);
    }

    public void execute() {
        while(!this.runnables.isEmpty()) {
            this.runnables.poll().run();
        }
    }
}
