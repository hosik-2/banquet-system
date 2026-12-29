package com.convention.banquet_system.exception;

import com.convention.banquet_system.auth.UnauthenticatedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ApiResponse(
            responseCode = "401",
            description = "로그인 사용자 인증 실패",
            content = @Content(mediaType = "application/json")
    )
    @ExceptionHandler(UnauthenticatedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthenticatedException(UnauthenticatedException e) {
        ErrorResponse response = new ErrorResponse(LocalDateTime.now(), ErrorCode.AUTHENTICATION_ERROR.name(), ErrorCode.AUTHENTICATION_ERROR.getMessage(), ErrorCode.AUTHENTICATION_ERROR.getStatus().value());
        return new ResponseEntity<>(response, ErrorCode.AUTHENTICATION_ERROR.getStatus());

    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException e) {
        ErrorCode errorCode = e.getErrorCode();
        ErrorResponse response = new ErrorResponse(LocalDateTime.now(), errorCode.name(), errorCode.getMessage(), errorCode.getStatus().value());
        return new ResponseEntity<>(response, errorCode.getStatus());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        ArrayList<ValidationErrorDetails> errorDetails = new ArrayList<>();
        for (FieldError fieldError : fieldErrors) {
            String field = fieldError.getField();
            String message = fieldError.getDefaultMessage();
            ValidationErrorDetails details = new ValidationErrorDetails(field, message);
            errorDetails.add(details);
        }

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                ErrorCode.VALIDATION_ERROR.name(),
                ErrorCode.VALIDATION_ERROR.getMessage(),
                ErrorCode.VALIDATION_ERROR.getStatus().value(),
                errorDetails
        );
        return new ResponseEntity<>(response, ErrorCode.VALIDATION_ERROR.getStatus());
    }

    @ApiResponse(
            responseCode = "500",
            description = "서버 내부 오류",
            content = @Content(mediaType = "application/json")
    )
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception e) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                ErrorCode.INTERNAL_SERVER_ERROR.name(),
                ErrorCode.INTERNAL_SERVER_ERROR.getMessage(),
                ErrorCode.INTERNAL_SERVER_ERROR.getStatus().value());

        log.error(e.getMessage());
        log.error(Arrays.toString(e.getStackTrace()));
        log.error("서버 내부 오류 발생", e);
        return new ResponseEntity<>(response, ErrorCode.INTERNAL_SERVER_ERROR.getStatus());

    }
}
