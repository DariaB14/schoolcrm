package com.example.schoolcrm.enums;

import lombok.Getter;

@Getter
public enum PaymentType {
    CASH("Наличные"), CARD("Карта");

    private final String displayName;

    PaymentType(String displayName) {
        this.displayName = displayName;
    }
}
