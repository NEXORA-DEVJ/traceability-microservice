package com.pragma.traceability_microservice.infrastructure.exceptionhandler;

import com.pragma.traceability_microservice.domain.exception.ExternalServiceException;
import com.pragma.traceability_microservice.domain.exception.ForbiddenOperationException;
import com.pragma.traceability_microservice.domain.exception.InvalidDataException;
import com.pragma.traceability_microservice.domain.exception.ResourceNotFoundException;
import com.pragma.traceability_microservice.domain.util.DomainConstants;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class ControllerAdvisor {

    private static final String UNEXPECTED_ERROR_LOG_MESSAGE = "Unexpected error";

    @ExceptionHandler(InvalidDataException.class)
    public ResponseEntity<ExceptionResponse> handleInvalidDataException(InvalidDataException exception) {

        return buildResponse(exception.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleResourceNotFoundException(ResourceNotFoundException exception) {

        return buildResponse(exception.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    public ResponseEntity<ExceptionResponse> handleForbiddenOperationException(ForbiddenOperationException exception) {

        return buildResponse(exception.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<ExceptionResponse> handleExternalServiceException(ExternalServiceException exception) {

        return buildResponse(exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionResponse> handleValidationException(MethodArgumentNotValidException exception) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> String.format(ExceptionResponseMessages.FIELD_ERROR_FORMAT,
                        error.getField(), error.getDefaultMessage()))
                .collect(Collectors.joining(ExceptionResponseMessages.FIELD_ERROR_SEPARATOR));

        return buildResponse(message, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ExceptionResponse> handleUnreadableMessageException() {

        return buildResponse(ExceptionResponseMessages.MALFORMED_REQUEST_BODY, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ExceptionResponse> handleTypeMismatchException() {

        return buildResponse(ExceptionResponseMessages.INVALID_PARAMETER_FORMAT, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ExceptionResponse> handleMethodNotSupportedException(HttpRequestMethodNotSupportedException exception) {

        String message = String.format(ExceptionResponseMessages.METHOD_NOT_ALLOWED, exception.getMethod());

        return buildResponse(message, HttpStatus.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ExceptionResponse> handleMediaTypeNotSupportedException() {

        return buildResponse(ExceptionResponseMessages.UNSUPPORTED_MEDIA_TYPE, HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ExceptionResponse> handleNoResourceFoundException() {

        return buildResponse(ExceptionResponseMessages.RESOURCE_PATH_NOT_FOUND, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionResponse> handleUnexpectedException(Exception exception) {

        log.error(UNEXPECTED_ERROR_LOG_MESSAGE, exception);

        return buildResponse(ExceptionResponseMessages.UNEXPECTED_ERROR, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<ExceptionResponse> buildResponse(String message, HttpStatus status) {

        ExceptionResponse response = new ExceptionResponse(
                message,
                status.value(),
                LocalDateTime.now(ZoneId.of(DomainConstants.TIME_ZONE_ID))
        );

        return ResponseEntity.status(status).body(response);
    }
}