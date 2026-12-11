package com.codurance.training.tasks.domain;

public final class TaskEntry {
    private final ProjectName project;
    private final Task task;

    public TaskEntry(ProjectName project, Task task) {
        this.project = project;
        this.task = task;
    }

    public ProjectName project() {
        return project;
    }

    public Task task() {
        return task;
    }
}
