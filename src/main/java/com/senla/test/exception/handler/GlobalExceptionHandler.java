package com.senla.test.exception.handler;

import com.senla.test.exception.BadRequestException;
import com.senla.test.exception.DataException;
import com.senla.test.exception.ForeignServiceException;
import com.senla.test.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NotFoundException ex) {
        log.info("Not found: {}", ex.getMessage());

        Map<String, String> error = new HashMap<>();
        error.put("Not found: ", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(DataException.class)
    public ResponseEntity<Map<String, String>> handleConflict(DataException ex) {
        log.info("Conflict: {}", ex.getMessage());

        Map<String, String> error = new HashMap<>();
        error.put("Conflict: ", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(ForeignServiceException.class)
    public ResponseEntity<Map<String, String>> handleConflict(ForeignServiceException ex) {
        log.info("Service unavailable: {}", ex.getMessage());

        Map<String, String> error = new HashMap<>();
        error.put("Service unavailable: ", ex.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, String>> handleConflict(BadRequestException ex) {
        log.info("Bad request: {}", ex.getMessage());

        Map<String, String> error = new HashMap<>();
        error.put("Bad request: ", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
}
