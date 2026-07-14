package com.timecore.modules.schedule.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum SchedulePriority {
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high");

    private final String value;

    SchedulePriority(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static SchedulePriority fromValue(String value) {
        for (SchedulePriority priority : values()) {
            if (priority.value.equalsIgnoreCase(value) || priority.name().equalsIgnoreCase(value)) {
                return priority;
            }
        }
        throw new IllegalArgumentException("未知日程优先级: " + value);
    }
}
