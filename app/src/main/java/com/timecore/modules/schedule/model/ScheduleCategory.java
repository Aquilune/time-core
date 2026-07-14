package com.timecore.modules.schedule.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ScheduleCategory {
    STUDY("study"),
    WORK("work"),
    LIFE("life"),
    COMMUNITY("community");

    private final String value;

    ScheduleCategory(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static ScheduleCategory fromValue(String value) {
        for (ScheduleCategory category : values()) {
            if (category.value.equalsIgnoreCase(value) || category.name().equalsIgnoreCase(value)) {
                return category;
            }
        }
        throw new IllegalArgumentException("未知日程分类: " + value);
    }
}
