package com.convention.banquet_system.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse {

    private LocalDateTime timestamp;

    private String errorCode; // "BANQUET_DUPLICATE" 같은 예외 출력

    private String errorMessage;

    private int status;

    private List<ValidationErrorDetails> errors;

    public ErrorResponse(LocalDateTime timestamp, String errorCode, String errorMessage, int status) {
        this.timestamp = timestamp;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.status = status;
    }
}


