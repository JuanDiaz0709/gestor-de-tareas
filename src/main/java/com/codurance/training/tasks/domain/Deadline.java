package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Objects;

public final class Deadline {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;

    private final LocalDate value;

    public Deadline(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Deadline cannot be empty.");
        }
        try {
            this.value = LocalDate.parse(value.trim(), FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Deadline must use format yyyy-MM-dd.");
        }
    }

    private Deadline(LocalDate value) {
        this.value = value;
    }

    public boolean isToday(Clock clock) {
        return value.equals(clock.today());
    }

    public boolean isSameDate(LocalDate date) {
        return value.equals(date);
    }

    public LocalDate asDate() {
        return value;
    }

    public int compareTo(Deadline other) {
        return this.value.compareTo(other.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Deadline deadline = (Deadline) o;
        return value.equals(deadline.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value.format(FORMAT);
    }
}
