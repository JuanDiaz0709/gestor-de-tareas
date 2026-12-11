package com.codurance.training.tasks.domain;

public enum TaskStatus {
    PENDING,
    DONE;

    public boolean isDone() {
        return this == DONE;
    }

    public TaskStatus markDone() {
        return DONE;
    }

    public TaskStatus markPending() {
        return PENDING;
    }
}
