package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.Clock;
import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.Task;
import com.codurance.training.tasks.domain.TaskCatalog;
import com.codurance.training.tasks.domain.TaskDescription;
import com.codurance.training.tasks.domain.TaskEntry;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.UnknownTaskException;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.fail;

public final class DomainTest {

    private static final class FixedClock implements Clock {
        private final LocalDate today;

        private FixedClock(LocalDate today) {
            this.today = today;
        }

        @Override
        public LocalDate today() {
            return today;
        }
    }

    @Test
    public void task_id_accepts_alphanumeric_values() {
        TaskId id = new TaskId("Task123");
        assertThat(id.value(), is("Task123"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void task_id_rejects_spaces() {
        new TaskId("bad id");
    }

    @Test(expected = IllegalArgumentException.class)
    public void task_id_rejects_special_characters() {
        new TaskId("bad!");
    }

    @Test(expected = IllegalArgumentException.class)
    public void task_id_rejects_empty_value() {
        new TaskId("");
    }

    @Test
    public void deadline_detects_today() {
        Clock clock = new FixedClock(LocalDate.of(2026, 12, 11));
        Deadline deadline = new Deadline("2026-12-11");
        assertThat(deadline.isToday(clock), is(true));
        assertThat(new Deadline("2026-12-12").isToday(clock), is(false));
    }

    @Test(expected = IllegalArgumentException.class)
    public void deadline_rejects_invalid_format() {
        new Deadline("11-12-2026");
    }

    @Test
    public void catalog_supports_deadline_today_and_delete() {
        Clock clock = new FixedClock(LocalDate.of(2026, 12, 11));
        TaskCatalog catalog = new TaskCatalog(clock);
        ProjectName project = new ProjectName("todos");

        catalog.addProject(project);
        catalog.addTask(project, new TaskId("t1"), new TaskDescription("Buy milk"));
        catalog.addTask(project, new TaskId("t2"), new TaskDescription("Buy bread"));

        catalog.assignDeadline(new TaskId("t1"), new Deadline("2026-12-11"));
        catalog.markDone(new TaskId("t2"));

        List<TaskEntry> today = catalog.tasksDueToday();
        assertThat(today.size(), is(1));
        assertThat(today.get(0).task().id().value(), is("t1"));

        catalog.deleteTask(new TaskId("t1"));
        try {
            catalog.markDone(new TaskId("t1"));
            fail("Expected UnknownTaskException");
        } catch (UnknownTaskException expected) {
            assertThat(expected.id().value(), is("t1"));
        }
    }

    @Test
    public void catalog_orders_by_deadline_with_no_deadline_last() {
        Clock clock = new FixedClock(LocalDate.of(2026, 12, 11));
        TaskCatalog catalog = new TaskCatalog(clock);
        ProjectName project = new ProjectName("todos");

        catalog.addProject(project);
        catalog.addTask(project, new TaskId("t1"), new TaskDescription("No deadline"));
        catalog.addTask(project, new TaskId("t2"), new TaskDescription("Later"));
        catalog.addTask(project, new TaskId("t3"), new TaskDescription("Soon"));

        catalog.assignDeadline(new TaskId("t2"), new Deadline("2026-12-20"));
        catalog.assignDeadline(new TaskId("t3"), new Deadline("2026-12-12"));

        List<TaskEntry> ordered = catalog.tasksByDeadline();
        assertThat(ordered.get(0).task().id().value(), is("t3"));
        assertThat(ordered.get(1).task().id().value(), is("t2"));
        assertThat(ordered.get(2).task().id().value(), is("t1"));
    }
}
