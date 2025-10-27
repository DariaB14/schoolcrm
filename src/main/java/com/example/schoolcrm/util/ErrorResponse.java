package com.example.schoolcrm.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Value;

import java.util.List;

@Value
public class ErrorResponse {
    String code;
    String message;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    List<String> details;

    public ErrorResponse(String code, String message) {
        this.code = code;
        this.message = message;
        this.details = null;
    }

    public ErrorResponse(String code, String message, List<String> details) {
        this.code = code;
        this.message = message;
        this.details = details;
    }
}
