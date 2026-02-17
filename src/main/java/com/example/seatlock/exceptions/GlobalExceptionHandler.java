package com.example.seatlock.exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SeatException.class)
    public ResponseEntity<String> handleSeatException(SeatException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
