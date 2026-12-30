package com.pragma.traceability_microservice.infrastructure.exceptionhandler;

import com.pragma.traceability_microservice.domain.exception.ExternalServiceException;
import com.pragma.traceability_microservice.domain.exception.InvalidOrderTraceDataException;
import com.pragma.traceability_microservice.domain.exception.NotOrderClientException;
import com.pragma.traceability_microservice.domain.exception.OrderTraceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ControllerAdvisorTest {

    private static final String DOMAIN_MESSAGE = "Domain error message";

    private final ControllerAdvisor controllerAdvisor = new ControllerAdvisor();

    @Test
    void shouldReturnBadRequestForInvalidData() {

        assertResponse(controllerAdvisor.handleInvalidDataException(new InvalidOrderTraceDataException(DOMAIN_MESSAGE)),
                HttpStatus.BAD_REQUEST, DOMAIN_MESSAGE);
    }

    @Test
    void shouldReturnNotFoundWhenResourceDoesNotExist() {

        assertResponse(controllerAdvisor.handleResourceNotFoundException(new OrderTraceNotFoundException(DOMAIN_MESSAGE)),
                HttpStatus.NOT_FOUND, DOMAIN_MESSAGE);
    }

    @Test
    void shouldReturnForbiddenWhenOperationIsNotAllowed() {

        assertResponse(controllerAdvisor.handleForbiddenOperationException(new NotOrderClientException(DOMAIN_MESSAGE)),
                HttpStatus.FORBIDDEN, DOMAIN_MESSAGE);
    }

    @Test
    void shouldReturnServiceUnavailableWhenAnotherServiceFails() {

        assertResponse(controllerAdvisor.handleExternalServiceException(new ExternalServiceException(DOMAIN_MESSAGE)),
                HttpStatus.SERVICE_UNAVAILABLE, DOMAIN_MESSAGE);
    }

    @Test
    void shouldReturnBadRequestForUnreadableBody() {

        assertResponse(controllerAdvisor.handleUnreadableMessageException(),
                HttpStatus.BAD_REQUEST, ExceptionResponseMessages.MALFORMED_REQUEST_BODY);
    }

    @Test
    void shouldReturnMethodNotAllowedWithTheRejectedMethod() {

        assertResponse(
                controllerAdvisor.handleMethodNotSupportedException(new HttpRequestMethodNotSupportedException("DELETE")),
                HttpStatus.METHOD_NOT_ALLOWED, "HTTP method DELETE is not supported for this endpoint");
    }

    @Test
    void shouldReturnUnsupportedMediaType() {

        assertResponse(controllerAdvisor.handleMediaTypeNotSupportedException(),
                HttpStatus.UNSUPPORTED_MEDIA_TYPE, ExceptionResponseMessages.UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    void shouldReturnNotFoundForUnknownPath() {

        assertResponse(controllerAdvisor.handleNoResourceFoundException(),
                HttpStatus.NOT_FOUND, ExceptionResponseMessages.RESOURCE_PATH_NOT_FOUND);
    }

    @Test
    void shouldHideDetailsOfUnexpectedErrors() {

        assertResponse(controllerAdvisor.handleUnexpectedException(new IllegalStateException("secret detail")),
                HttpStatus.INTERNAL_SERVER_ERROR, ExceptionResponseMessages.UNEXPECTED_ERROR);
    }

    private void assertResponse(ResponseEntity<ExceptionResponse> response, HttpStatus status, String message) {

        assertEquals(status, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(message, response.getBody().message());
        assertEquals(status.value(), response.getBody().statusCode());
        assertNotNull(response.getBody().timestamp());
    }
}