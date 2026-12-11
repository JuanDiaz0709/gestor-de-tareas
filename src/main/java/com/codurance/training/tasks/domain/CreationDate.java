package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.util.Objects;

public final class CreationDate {
    private final LocalDate value;

    public CreationDate(LocalDate value) {
        if (value == null) {
            throw new IllegalArgumentException("Creation date cannot be null.");
        }
        this.value = value;
    }

    public LocalDate asDate() {
        return value;
    }

    public int compareTo(CreationDate other) {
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
        CreationDate that = (CreationDate) o;
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
