package com.example.schoolcrm.enums;

import lombok.Getter;

@Getter
public enum Language {
    ENGLISH("Английский"),
    SPANISH("Испанский"),
    GERMAN("Немецкий"),
    FRENCH("Французский"),
    ITALIAN("Итальянский"),
    CHINESE("Китайский"),
    JAPANESE("Японский");

    private final String displayName;

    Language(String displayName) {
        this.displayName = displayName;
    }
}
