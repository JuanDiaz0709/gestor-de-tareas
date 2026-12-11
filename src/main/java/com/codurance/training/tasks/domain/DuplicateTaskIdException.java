package com.codurance.training.tasks.domain;

public final class DuplicateTaskIdException extends RuntimeException {
    private final TaskId id;

    public DuplicateTaskIdException(TaskId id) {
        super("Duplicate task id: " + id.value());
        this.id = id;
    }

    public TaskId id() {
        return id;
    }
}
