package com.codurance.training.tasks;

import com.codurance.training.tasks.console.SystemClock;
import com.codurance.training.tasks.domain.Clock;
import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.DuplicateTaskIdException;
import com.codurance.training.tasks.domain.Project;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.Task;
import com.codurance.training.tasks.domain.TaskCatalog;
import com.codurance.training.tasks.domain.TaskDescription;
import com.codurance.training.tasks.domain.TaskEntry;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.UnknownProjectException;
import com.codurance.training.tasks.domain.UnknownTaskException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.List;

public final class TaskList {
    private static final String QUIT = "quit";

    private final BufferedReader in;
    private final PrintWriter out;
    private final TaskCatalog catalog;

    public static void main(String[] args) throws Exception {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out);
        new TaskList(in, out, new SystemClock()).run();
    }

    public TaskList(BufferedReader reader, PrintWriter writer) {
        this(reader, writer, new SystemClock());
    }

    public TaskList(BufferedReader reader, PrintWriter writer, Clock clock) {
        this.in = reader;
        this.out = writer;
        this.catalog = new TaskCatalog(clock);
    }

    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            String command;
            try {
                command = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (command.equals(QUIT)) {
                break;
            }
            execute(command);
        }
    }

    private void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);
        String command = commandRest[0];
        switch (command) {
            case "show":
                viewByProject();
                break;
            case "add":
                add(commandRest[1]);
                break;
            case "check":
                check(commandRest[1]);
                break;
            case "uncheck":
                uncheck(commandRest[1]);
                break;
            case "deadline":
                deadline(commandRest[1]);
                break;
            case "today":
                today();
                break;
            case "delete":
                delete(commandRest[1]);
                break;
            case "view":
                view(commandRest[1]);
                break;
            case "help":
                help();
                break;
            default:
                error(command);
                break;
        }
    }

    private void view(String commandLine) {
        if ("by project".equals(commandLine)) {
            viewByProject();
        } else if ("by date".equals(commandLine)) {
            viewByDate();
        } else if ("by deadline".equals(commandLine)) {
            viewByDeadline();
        } else {
            error("view " + commandLine);
        }
    }

    private void viewByProject() {
        for (Project project : catalog.projects()) {
            out.println(project.name().value());
            for (Task task : project.tasks()) {
                printTask(task);
            }
            out.println();
        }
    }

    private void viewByDate() {
        Map<String, List<TaskEntry>> byDate = new LinkedHashMap<String, List<TaskEntry>>();
        for (TaskEntry entry : catalog.tasksByDate()) {
            String key = entry.task().createdOn().toString();
            if (!byDate.containsKey(key)) {
                byDate.put(key, new ArrayList<TaskEntry>());
            }
            byDate.get(key).add(entry);
        }
        for (Map.Entry<String, List<TaskEntry>> group : byDate.entrySet()) {
            out.println(group.getKey());
            for (TaskEntry entry : group.getValue()) {
                printTaskWithProject(entry);
            }
            out.println();
        }
    }

    private void viewByDeadline() {
        Map<String, List<TaskEntry>> groups = new LinkedHashMap<String, List<TaskEntry>>();
        for (TaskEntry entry : catalog.tasksByDeadline()) {
            String key = entry.task().hasDeadline() ? entry.task().deadline().get().toString() : "No deadline";
            if (!groups.containsKey(key)) {
                groups.put(key, new ArrayList<TaskEntry>());
            }
            groups.get(key).add(entry);
        }
        for (Map.Entry<String, List<TaskEntry>> group : groups.entrySet()) {
            out.println(group.getKey());
            for (TaskEntry entry : group.getValue()) {
                printTaskWithProject(entry);
            }
            out.println();
        }
    }

    private void printTask(Task task) {
        StringBuilder line = new StringBuilder();
        line.append(String.format("    [%c] %s: %s", (task.isDone() ? 'x' : ' '), task.id().value(), task.description().value()));
        if (task.hasDeadline()) {
            line.append(" due:").append(task.deadline().get().toString());
        }
        out.println(line.toString());
    }

    private void printTaskWithProject(TaskEntry entry) {
        StringBuilder line = new StringBuilder();
        line.append(String.format("    [%c] %s: %s (%s)",
                (entry.task().isDone() ? 'x' : ' '),
                entry.task().id().value(),
                entry.task().description().value(),
                entry.project().value()));
        if (entry.task().hasDeadline()) {
            line.append(" due:").append(entry.task().deadline().get().toString());
        }
        out.println(line.toString());
    }

    private void add(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            addProject(subcommandRest[1]);
        } else if (subcommand.equals("task")) {
            String[] projectTask = subcommandRest[1].split(" ", 3);
            addTask(projectTask[0], projectTask[1], projectTask[2]);
        }
    }

    private void addProject(String name) {
        catalog.addProject(new ProjectName(name));
    }

    private void addTask(String project, String id, String description) {
        try {
            catalog.addTask(new ProjectName(project), new TaskId(id), new TaskDescription(description));
        } catch (UnknownProjectException e) {
            out.printf("Could not find a project with the name \"%s\".", project);
            out.println();
        } catch (IllegalArgumentException e) {
            out.printf("Invalid task id: \"%s\". Task ids must be alphanumeric without spaces or special characters.", id);
            out.println();
        } catch (DuplicateTaskIdException e) {
            out.printf("Task id \"%s\" already exists.", id);
            out.println();
        }
    }

    private void check(String idString) {
        setDone(idString, true);
    }

    private void uncheck(String idString) {
        setDone(idString, false);
    }

    private void setDone(String idString, boolean done) {
        try {
            TaskId id = new TaskId(idString);
            if (done) {
                catalog.markDone(id);
            } else {
                catalog.markPending(id);
            }
        } catch (IllegalArgumentException e) {
            out.printf("Invalid task id: \"%s\". Task ids must be alphanumeric without spaces or special characters.", idString);
            out.println();
        } catch (UnknownTaskException e) {
            out.printf("Could not find a task with an ID of %s.", idString);
            out.println();
        }
    }

    private void deadline(String commandLine) {
        String[] parts = commandLine.split(" ", 2);
        TaskId id;
        try {
            id = new TaskId(parts[0]);
        } catch (IllegalArgumentException e) {
            out.printf("Invalid task id: \"%s\". Task ids must be alphanumeric without spaces or special characters.", parts[0]);
            out.println();
            return;
        }
        Deadline deadline;
        try {
            deadline = new Deadline(parts[1]);
        } catch (IllegalArgumentException e) {
            out.printf("Invalid deadline: \"%s\". Use format yyyy-MM-dd.", parts[1]);
            out.println();
            return;
        }
        try {
            catalog.assignDeadline(id, deadline);
        } catch (UnknownTaskException e) {
            out.printf("Could not find a task with an ID of %s.", parts[0]);
            out.println();
        }
    }

    private void today() {
        Map<ProjectName, List<Task>> byProject = new LinkedHashMap<ProjectName, List<Task>>();
        for (TaskEntry entry : catalog.tasksDueToday()) {
            if (!byProject.containsKey(entry.project())) {
                byProject.put(entry.project(), new ArrayList<Task>());
            }
            byProject.get(entry.project()).add(entry.task());
        }
        for (Map.Entry<ProjectName, List<Task>> project : byProject.entrySet()) {
            out.println(project.getKey().value());
            for (Task task : project.getValue()) {
                printTask(task);
            }
            out.println();
        }
    }

    private void delete(String idString) {
        try {
            catalog.deleteTask(new TaskId(idString));
        } catch (IllegalArgumentException e) {
            out.printf("Invalid task id: \"%s\". Task ids must be alphanumeric without spaces or special characters.", idString);
            out.println();
        } catch (UnknownTaskException e) {
            out.printf("Could not find a task with an ID of %s.", idString);
            out.println();
        }
    }

    private void help() {
        out.println("Commands:");
        out.println("  view by project");
        out.println("  view by date");
        out.println("  view by deadline");
        out.println("  add project <project name>");
        out.println("  add task <project name> <task ID> <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <task ID> <date>");
        out.println("  today");
        out.println("  delete <task ID>");
        out.println();
    }

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }
}
