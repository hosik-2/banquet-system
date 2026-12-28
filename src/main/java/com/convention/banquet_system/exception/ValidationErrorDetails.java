package com.convention.banquet_system.exception;

import org.springframework.validation.FieldError;

public record ValidationErrorDetails(
        String field,
        String message
) {

}
