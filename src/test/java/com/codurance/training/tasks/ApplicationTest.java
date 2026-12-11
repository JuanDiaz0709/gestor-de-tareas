package com.codurance.training.tasks;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.PrintWriter;
import java.time.LocalDate;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static java.lang.System.lineSeparator;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class ApplicationTest {
    public static final String PROMPT = "> ";
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 11);

    private final PipedOutputStream inStream = new PipedOutputStream();
    private final PrintWriter inWriter = new PrintWriter(inStream, true);

    private final PipedInputStream outStream = new PipedInputStream();
    private final BufferedReader outReader = new BufferedReader(new InputStreamReader(outStream));

    private Thread applicationThread;

    public ApplicationTest() throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(new PipedInputStream(inStream)));
        PrintWriter out = new PrintWriter(new PipedOutputStream(outStream), true);
        TaskList taskList = new TaskList(in, out, new FixedClock(TODAY));
        applicationThread = new Thread(taskList::run);
    }

    private static final class FixedClock implements com.codurance.training.tasks.domain.Clock {
        private final LocalDate today;

        private FixedClock(LocalDate today) {
            this.today = today;
        }

        @Override
        public LocalDate today() {
            return today;
        }
    }

    @Before public void start_the_application() {
        applicationThread.start();
    }

    @After public void kill_the_application() throws IOException, InterruptedException {
        if (!stillRunning()) {
            return;
        }
        Thread.sleep(1000);
        if (!stillRunning()) {
            return;
        }
        applicationThread.interrupt();
        throw new IllegalStateException("The application is still running.");
    }

    @Test(timeout = 1000) public void it_works() throws IOException {
        execute("show");

        execute("add project secrets");
        execute("add task secrets 1 Eat more donuts.");
        execute("add task secrets 2 Destroy all humans.");

        execute("show");
        readLines(
                "secrets",
                "    [ ] 1: Eat more donuts.",
                "    [ ] 2: Destroy all humans.",
                ""
        );

        execute("add project training");
        execute("add task training 3 Four Elements of Simple Design");
        execute("add task training 4 SOLID");
        execute("add task training 5 Coupling and Cohesion");
        execute("add task training 6 Primitive Obsession");
        execute("add task training 7 Outside-In TDD");
        execute("add task training 8 Interaction-Driven Design");

        execute("check 1");
        execute("check 3");
        execute("check 5");
        execute("check 6");

        execute("show");
        readLines(
                "secrets",
                "    [x] 1: Eat more donuts.",
                "    [ ] 2: Destroy all humans.",
                "",
                "training",
                "    [x] 3: Four Elements of Simple Design",
                "    [ ] 4: SOLID",
                "    [x] 5: Coupling and Cohesion",
                "    [x] 6: Primitive Obsession",
                "    [ ] 7: Outside-In TDD",
                "    [ ] 8: Interaction-Driven Design",
                ""
        );

        execute("quit");
    }

    @Test(timeout = 1000) public void deadline_command_assigns_a_due_date() throws IOException {
        execute("add project todos");
        execute("add task todos t1 Buy milk");
        execute("add task todos t2 Buy bread");

        execute("deadline t1 2026-12-15");

        execute("show");
        readLines(
                "todos",
                "    [ ] t1: Buy milk due:2026-12-15",
                "    [ ] t2: Buy bread",
                ""
        );

        execute("quit");
    }

    @Test(timeout = 1000) public void today_shows_pending_tasks_due_today() throws IOException {
        execute("add project todos");
        execute("add task todos t1 Buy milk");
        execute("add task todos t2 Buy bread");
        execute("add task todos t3 Pay bills");

        execute("deadline t1 2026-12-11");
        execute("deadline t2 2026-12-15");
        execute("deadline t3 2026-12-11");
        execute("check t3");

        execute("today");
        readLines(
                "todos",
                "    [ ] t1: Buy milk due:2026-12-11",
                ""
        );

        execute("quit");
    }

    @Test(timeout = 1000) public void custom_ids_are_supported_and_validated() throws IOException {
        execute("add project demo");
        execute("add task demo myTask1 Do something");

        execute("show");
        readLines(
                "demo",
                "    [ ] myTask1: Do something",
                ""
        );

        execute("add task demo bad!id Invalid");
        readLines("Invalid task id: \"bad!id\". Task ids must be alphanumeric without spaces or special characters.");

        execute("add task demo myTask2 Valid again");
        execute("check myTask2");
        execute("show");
        readLines(
                "demo",
                "    [ ] myTask1: Do something",
                "    [x] myTask2: Valid again",
                ""
        );

        execute("quit");
    }

    @Test(timeout = 1000) public void delete_removes_task_by_id() throws IOException {
        execute("add project todos");
        execute("add task todos t1 Buy milk");
        execute("add task todos t2 Buy bread");

        execute("delete t1");

        execute("show");
        readLines(
                "todos",
                "    [ ] t2: Buy bread",
                ""
        );

        execute("delete missing");
        readLines("Could not find a task with an ID of missing.");

        execute("quit");
    }

    @Test(timeout = 1000) public void view_by_project_date_and_deadline() throws IOException {
        execute("add project secrets");
        execute("add task secrets t1 Eat more donuts.");
        execute("add task secrets t2 Destroy all humans.");
        execute("add project training");
        execute("add task training t3 Four Elements of Simple Design");

        execute("deadline t2 2026-12-15");
        execute("deadline t3 2026-12-11");

        execute("view by project");
        readLines(
                "secrets",
                "    [ ] t1: Eat more donuts.",
                "    [ ] t2: Destroy all humans. due:2026-12-15",
                "",
                "training",
                "    [ ] t3: Four Elements of Simple Design due:2026-12-11",
                ""
        );

        execute("view by deadline");
        readLines(
                "2026-12-11",
                "    [ ] t3: Four Elements of Simple Design (training) due:2026-12-11",
                "",
                "2026-12-15",
                "    [ ] t2: Destroy all humans. (secrets) due:2026-12-15",
                "",
                "No deadline",
                "    [ ] t1: Eat more donuts. (secrets)",
                ""
        );

        execute("view by date");
        readLines(
                "2026-12-11",
                "    [ ] t1: Eat more donuts. (secrets)",
                "    [ ] t2: Destroy all humans. (secrets) due:2026-12-15",
                "    [ ] t3: Four Elements of Simple Design (training) due:2026-12-11",
                ""
        );

        execute("quit");
    }

    private void execute(String command) throws IOException {
        read(PROMPT);
        write(command);
    }

    private void read(String expectedOutput) throws IOException {
        int length = expectedOutput.length();
        char[] buffer = new char[length];
        outReader.read(buffer, 0, length);
        assertThat(String.valueOf(buffer), is(expectedOutput));
    }

    private void readLines(String... expectedOutput) throws IOException {
        for (String line : expectedOutput) {
            read(line + lineSeparator());
        }
    }

    private void write(String input) {
        inWriter.println(input);
    }

    private boolean stillRunning() {
        return applicationThread != null && applicationThread.isAlive();
    }
}
