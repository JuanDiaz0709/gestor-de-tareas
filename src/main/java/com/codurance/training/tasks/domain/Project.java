package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class Project {
    private final ProjectName name;
    private final List<Task> tasks = new ArrayList<Task>();

    public Project(ProjectName name) {
        this.name = name;
    }

    public ProjectName name() {
        return name;
    }

    public List<Task> tasks() {
        return Collections.unmodifiableList(tasks);
    }

    public void addTask(Task task) {
        tasks.add(task);
    }

    public Optional<Task> findTask(TaskId id) {
        for (Task task : tasks) {
            if (task.id().equals(id)) {
                return Optional.of(task);
            }
        }
        return Optional.empty();
    }

    public boolean removeTask(TaskId id) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).id().equals(id)) {
                tasks.remove(i);
                return true;
            }
        }
        return false;
    }
}
