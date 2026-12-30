package com.project.cardapplication.exception;

import com.project.cardapplication.dto.ApiErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleStatusException(
            ResponseStatusException exception,
            HttpServletRequest request,
            HttpServletResponse response) {

        return ResponseEntity.status(exception.getStatusCode())
                .headers(exception.getHeaders())
                .body(buildError(
                        exception.getStatusCode(),
                        exception.getReason(),
                        request,
                        response,
                        Map.of()
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request,
            HttpServletResponse response) {

        Map<String, String> fieldErrors = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error -> fieldErrors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()
                ));

        return ResponseEntity.badRequest().body(buildError(
                HttpStatus.BAD_REQUEST,
                "Request validation failed",
                request,
                response,
                fieldErrors
        ));
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ApiErrorResponse> handleInvalidRequest(
            Exception exception,
            HttpServletRequest request,
            HttpServletResponse response) {

        return ResponseEntity.badRequest().body(buildError(
                HttpStatus.BAD_REQUEST,
                "Invalid request format or parameter",
                request,
                response,
                Map.of()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedException(
            Exception exception,
            HttpServletRequest request,
            HttpServletResponse response) {

        if (exception instanceof ErrorResponse error) {
            return ResponseEntity.status(error.getStatusCode())
                    .headers(error.getHeaders())
                    .body(buildError(
                            error.getStatusCode(),
                            "Request could not be processed",
                            request,
                            response,
                            Map.of()
                    ));
        }

        logger.error("Unexpected error | requestId={} | type={}",
                response.getHeader("X-Request-ID"),
                exception.getClass().getName());

        return ResponseEntity.internalServerError().body(buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred",
                request,
                response,
                Map.of()
        ));
    }

    private ApiErrorResponse buildError(
            HttpStatusCode status,
            String message,
            HttpServletRequest request,
            HttpServletResponse response,
            Map<String, String> fieldErrors) {

        return new ApiErrorResponse(
                OffsetDateTime.now(ZoneId.of("Asia/Kuala_Lumpur")),
                status.value(),
                message,
                request.getRequestURI(),
                response.getHeader("X-Request-ID"),
                fieldErrors
        );
    }
}