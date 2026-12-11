package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class TaskCatalog {
    private final Map<ProjectName, Project> projects = new LinkedHashMap<ProjectName, Project>();
    private final Clock clock;

    public TaskCatalog(Clock clock) {
        this.clock = clock;
    }

    public void addProject(ProjectName name) {
        projects.put(name, new Project(name));
    }

    public void addTask(ProjectName projectName, TaskId id, TaskDescription description) {
        Project project = projects.get(projectName);
        if (project == null) {
            throw new UnknownProjectException(projectName);
        }
        if (findTask(id).isPresent()) {
            throw new DuplicateTaskIdException(id);
        }
        project.addTask(new Task(id, description, new CreationDate(clock.today())));
    }

    public void markDone(TaskId id) {
        taskOrThrow(id).markDone();
    }

    public void markPending(TaskId id) {
        taskOrThrow(id).markPending();
    }

    public void assignDeadline(TaskId id, Deadline deadline) {
        taskOrThrow(id).assignDeadline(deadline);
    }

    public void deleteTask(TaskId id) {
        for (Project project : projects.values()) {
            if (project.removeTask(id)) {
                return;
            }
        }
        throw new UnknownTaskException(id);
    }

    public List<Project> projects() {
        return Collections.unmodifiableList(new ArrayList<Project>(projects.values()));
    }

    public List<TaskEntry> allTasks() {
        List<TaskEntry> entries = new ArrayList<TaskEntry>();
        for (Project project : projects.values()) {
            for (Task task : project.tasks()) {
                entries.add(new TaskEntry(project.name(), task));
            }
        }
        return entries;
    }

    public List<TaskEntry> tasksDueToday() {
        List<TaskEntry> entries = new ArrayList<TaskEntry>();
        for (Project project : projects.values()) {
            for (Task task : project.tasks()) {
                if (task.isPending() && task.isDueToday(clock)) {
                    entries.add(new TaskEntry(project.name(), task));
                }
            }
        }
        return entries;
    }

    public List<TaskEntry> tasksByDate() {
        List<TaskEntry> entries = allTasks();
        Collections.sort(entries, new Comparator<TaskEntry>() {
            @Override
            public int compare(TaskEntry a, TaskEntry b) {
                int byDate = a.task().createdOn().compareTo(b.task().createdOn());
                if (byDate != 0) {
                    return byDate;
                }
                int byProject = a.project().value().compareTo(b.project().value());
                if (byProject != 0) {
                    return byProject;
                }
                return a.task().id().value().compareTo(b.task().id().value());
            }
        });
        return entries;
    }

    public List<TaskEntry> tasksByDeadline() {
        List<TaskEntry> withDeadline = new ArrayList<TaskEntry>();
        List<TaskEntry> withoutDeadline = new ArrayList<TaskEntry>();
        for (TaskEntry entry : allTasks()) {
            if (entry.task().hasDeadline()) {
                withDeadline.add(entry);
            } else {
                withoutDeadline.add(entry);
            }
        }
        Collections.sort(withDeadline, new Comparator<TaskEntry>() {
            @Override
            public int compare(TaskEntry a, TaskEntry b) {
                Deadline da = a.task().deadline().get();
                Deadline db = b.task().deadline().get();
                int byDeadline = da.compareTo(db);
                if (byDeadline != 0) {
                    return byDeadline;
                }
                int byProject = a.project().value().compareTo(b.project().value());
                if (byProject != 0) {
                    return byProject;
                }
                return a.task().id().value().compareTo(b.task().id().value());
            }
        });
        withDeadline.addAll(withoutDeadline);
        return withDeadline;
    }

    public Optional<Task> findTask(TaskId id) {
        for (Project project : projects.values()) {
            Optional<Task> found = project.findTask(id);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    private Task taskOrThrow(TaskId id) {
        Optional<Task> task = findTask(id);
        if (!task.isPresent()) {
            throw new UnknownTaskException(id);
        }
        return task.get();
    }
}
