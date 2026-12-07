package dromon.api.backend.modules.authorization.enums;

import java.time.Duration;

public enum PeriodKind {

    DAILY(Duration.ofDays(1)),
    WEEKLY(Duration.ofDays(7));

    private final Duration duration;

    PeriodKind(Duration duration) {
        this.duration = duration;
    }

    public Duration getDuration() {
        return duration;
    }
}