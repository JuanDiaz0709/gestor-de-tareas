package com.codurance.training.tasks.domain;

public final class UnknownTaskException extends RuntimeException {
    private final TaskId id;

    public UnknownTaskException(TaskId id) {
        super("Unknown task: " + id.value());
        this.id = id;
    }

    public TaskId id() {
        return id;
    }
}
