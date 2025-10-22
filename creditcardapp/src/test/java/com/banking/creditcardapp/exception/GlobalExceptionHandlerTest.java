package com.banking.creditcardapp.exception;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.banking.creditcardapp.constants.ResponseMessages;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @SuppressWarnings("null")
    @Test
    void handleDuplicateCustomer_shouldReturnConflictResponse() {
        String message = "Customer already exists";
        DuplicateCustomerException ex = new DuplicateCustomerException(message);

        ResponseEntity<Map<String, String>> response = handler.handleDuplicateCustomer(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(message, response.getBody().get("error"));
    }

    @SuppressWarnings("null")
    @Test
    void handleValidationErrors_shouldReturnBadRequestWithFieldErrors() {
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError error1 = new FieldError("object", "email", "Email is invalid");
        FieldError error2 = new FieldError("object", "salary", "Salary must be positive");

        when(bindingResult.getFieldErrors()).thenReturn(List.of(error1, error2));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<Map<String, String>> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, String> body = response.getBody();
        assertEquals("Email is invalid", body.get("email"));
        assertEquals("Salary must be positive", body.get("salary"));
        assertEquals(ResponseMessages.VALIDATION_FAILED, body.get("message"));
    }

    @SuppressWarnings("null")
    @Test
    void handleGenericException_shouldReturnInternalServerError() {
        Exception ex = new RuntimeException("Something went wrong");

        ResponseEntity<Map<String, String>> response = handler.handleGenericException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<String, String> body = response.getBody();
        assertEquals(ResponseMessages.UNEXPECTED_ERROR, body.get("error"));
        assertEquals("Something went wrong", body.get("details"));
    }
}
