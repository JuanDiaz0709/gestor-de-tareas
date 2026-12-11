package com.codurance.training.tasks.domain;

import java.util.Optional;

public final class Task {
    private final TaskId id;
    private final TaskDescription description;
    private final CreationDate createdOn;
    private TaskStatus status;
    private Deadline deadline;

    public Task(TaskId id, TaskDescription description, CreationDate createdOn) {
        this.id = id;
        this.description = description;
        this.createdOn = createdOn;
        this.status = TaskStatus.PENDING;
        this.deadline = null;
    }

    public TaskId id() {
        return id;
    }

    public TaskDescription description() {
        return description;
    }

    public CreationDate createdOn() {
        return createdOn;
    }

    public TaskStatus status() {
        return status;
    }

    public Optional<Deadline> deadline() {
        return Optional.ofNullable(deadline);
    }

    public boolean hasDeadline() {
        return deadline != null;
    }

    public boolean isDone() {
        return status.isDone();
    }

    public boolean isPending() {
        return !status.isDone();
    }

    public boolean isDueToday(Clock clock) {
        return hasDeadline() && deadline.isToday(clock);
    }

    public void markDone() {
        status = status.markDone();
    }

    public void markPending() {
        status = status.markPending();
    }

    public void assignDeadline(Deadline deadline) {
        this.deadline = deadline;
    }
}
