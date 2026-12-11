package com.codurance.training.tasks.domain;

import java.util.Objects;

public final class TaskId {
    private final String value;

    public TaskId(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Task id cannot be null.");
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Task id cannot be empty.");
        }
        if (!trimmed.matches("[A-Za-z0-9]+")) {
            throw new IllegalArgumentException("Task id must be alphanumeric without spaces or special characters.");
        }
        this.value = trimmed;
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        TaskId taskId = (TaskId) o;
        return value.equals(taskId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
