package com.codurance.training.tasks.domain;

public final class UnknownProjectException extends RuntimeException {
    private final ProjectName name;

    public UnknownProjectException(ProjectName name) {
        super("Unknown project: " + name.value());
        this.name = name;
    }

    public ProjectName name() {
        return name;
    }
}
