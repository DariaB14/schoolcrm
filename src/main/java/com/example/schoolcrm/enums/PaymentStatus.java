package com.example.schoolcrm.enums;

import lombok.Getter;

@Getter
public enum PaymentStatus {
     PENDING("В ожидании"),
     COMPLETED("Оплачен"),
     FAILED("Не оплачен");

     private final String displayName;

     PaymentStatus(String displayName) {
          this.displayName = displayName;
     }
}
