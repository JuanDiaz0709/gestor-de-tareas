package com.codurance.training.tasks.console;

import com.codurance.training.tasks.domain.Clock;
import java.time.LocalDate;

public final class SystemClock implements Clock {
    @Override
    public LocalDate today() {
        return LocalDate.now();
    }
}
