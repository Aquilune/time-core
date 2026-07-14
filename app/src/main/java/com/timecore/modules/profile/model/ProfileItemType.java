package com.timecore.modules.profile.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ProfileItemType {
    SKILL("skill"),
    STRENGTH("strength"),
    GOAL("goal"),
    MILESTONE("milestone"),
    SHOWCASE("showcase"),
    VALUE("value"),
    AFFIRMATION("affirmation");

    private final String value;

    ProfileItemType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static ProfileItemType fromValue(String value) {
        for (ProfileItemType type : values()) {
            if (type.value.equalsIgnoreCase(value) || type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown profile item type: " + value);
    }
}
