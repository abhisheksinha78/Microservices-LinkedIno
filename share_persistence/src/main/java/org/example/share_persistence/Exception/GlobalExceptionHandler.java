package org.example.share_persistence.Exception;



import org.example.share_persistence.MapBuilder.MapBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<?> handleResourceNotFound(UserNotFoundException ex) {
        return new ResponseEntity<>(MapBuilder.of("error", ex.getMessage()), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "Validation failed");
        response.put("errors", fieldErrors);

        return new ResponseEntity<>(MapBuilder.of(response), HttpStatus.BAD_REQUEST);
    }

    // Custom Exception Handlers

    @ExceptionHandler(UserFilterException.class)
    public ResponseEntity<Map<String, Object>> handleUserFilterException(UserFilterException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "filter error");
        response.put("errors", "check your filter condition");
        return new ResponseEntity<>(MapBuilder.of(response), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(FilterfeildErrorException.class)
    public ResponseEntity<Map<String, Object>> handleNullPointerCustomException(FilterfeildErrorException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("errors", ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }


    // Fallback for any other exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneralException(Exception ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "UNexpected error");
        response.put("errors", ex.getMessage());
        return new ResponseEntity<>(MapBuilder.of(response), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // Handle custom business exceptions
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}
