package com.example.schoolcrm.enums;

import lombok.Getter;

@Getter
public enum LessonStatus {
    PLANNED("Запланирован"),
    COMPLETED("Завершен"),
    CANCELLED("Отменен");

    private final String displayName;

    LessonStatus(String displayName) {
        this.displayName = displayName;
    }
}
