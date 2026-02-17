package com.example.seatlock;

import com.example.seatlock.exceptions.SeatException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SeatExceptionTest {

    @Test
    void shouldStoreCorrectMessage() {
        SeatException ex = new SeatException("Seat already locked");
        assertEquals("Seat already locked", ex.getMessage());
    }

    @Test
    void shouldBeInstanceOfRuntimeException() {
        SeatException ex = new SeatException("Error");
        assertInstanceOf(RuntimeException.class, ex);
    }
}
