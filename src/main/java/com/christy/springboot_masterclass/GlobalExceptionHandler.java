package com.christy.springboot_masterclass;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler { // Handles validation errors

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class); // LoggerFactory to create logger to record application messages

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(   // Body will now use ApiError
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        ApiError errorResponse = new ApiError(
                HttpStatus.BAD_REQUEST.value(),  // Supplies the HTTP Status code 400
                "Validation failed",    // Gives the response a general message
                errors
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    @ExceptionHandler(StudentNotFoundException.class)
    public ResponseEntity<ApiError> handleStudentNotFound(
            StudentNotFoundException ex) {

        ApiError error = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND) // Catches exception and returns 404 not found
                .body(error);

    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(
            IllegalArgumentException ex) {

        ApiError error = new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error); // Returns error details
    }

    @ExceptionHandler(Exception.class)   // Handles general exceptions that aren't handled by a more specific handler
    public ResponseEntity<ApiError> handleGeneralException(Exception ex) {

        logger.error("An unexpected error occurred!", ex);

        ApiError error = new ApiError(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected error occurred!"
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR) // Catches exception and returns 500 error
                .body(error);
    }
}