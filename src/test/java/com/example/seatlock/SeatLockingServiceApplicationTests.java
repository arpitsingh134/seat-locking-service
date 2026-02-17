package com.example.seatlock;

import com.example.seatlock.dto.Seat;
import com.example.seatlock.dto.SeatSummaryResponse;
import com.example.seatlock.enums.SeatStatus;
import com.example.seatlock.exceptions.SeatException;
import com.example.seatlock.repository.SeatRepository;
import com.example.seatlock.service.SeatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SeatServiceTest {

    private SeatRepository seatRepository;
    private StringRedisTemplate redisTemplate;
    private ValueOperations<String, String> valueOperations;
    private SeatService seatService;

    @BeforeEach
    void setup() {
        seatRepository = mock(SeatRepository.class);
        redisTemplate = mock(StringRedisTemplate.class);
        valueOperations = mock(ValueOperations.class);

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        seatService = new SeatService(seatRepository, redisTemplate);
    }

    @Test
    void shouldLockSeatSuccessfully() {

        Seat seat = new Seat(1L, 1L, "A1", SeatStatus.AVAILABLE);

        when(seatRepository.findByShowIdAndSeatNumber(1L, "A1"))
                .thenReturn(Optional.of(seat));
        when(valueOperations.setIfAbsent(anyString(), anyString(), anyLong(), any(TimeUnit.class)))
                .thenReturn(true);

        String result = seatService.lockSeat(1L, "A1", "U1");

        assertEquals("Seat locked successfully", result);
    }

    @Test
    void shouldThrowExceptionWhenSeatAlreadyLocked() {

        when(valueOperations.setIfAbsent(anyString(), anyString(), anyLong(), any(TimeUnit.class)))
                .thenReturn(false);

        assertThrows(SeatException.class, () ->
                seatService.lockSeat(1L, "A1", "U1"));
    }

    @Test
    void shouldConfirmSeatSuccessfully() {

        Seat seat = new Seat(1L, 1L, "A1", SeatStatus.AVAILABLE);

        when(seatRepository.findByShowIdAndSeatNumber(1L, "A1"))
                .thenReturn(Optional.of(seat));

        String result = seatService.confirmSeat(1L, "A1");

        assertEquals("Seat booked successfully", result);
        assertEquals(SeatStatus.BOOKED, seat.getStatus());
        verify(seatRepository).save(seat);
    }

    @Test
    void shouldThrowExceptionWhenSeatAlreadyBooked() {

        Seat seat = new Seat(1L, 1L, "A1", SeatStatus.BOOKED);

        when(seatRepository.findByShowIdAndSeatNumber(1L, "A1"))
                .thenReturn(Optional.of(seat));

        assertThrows(SeatException.class, () ->
                seatService.confirmSeat(1L, "A1"));
    }

    @Test
    void shouldNotAllowLockingAlreadyBookedSeat() {

        Seat seat = new Seat(1L, 1L, "A1", SeatStatus.BOOKED);

        when(seatRepository.findByShowIdAndSeatNumber(1L, "A1"))
                .thenReturn(Optional.of(seat));

        assertThrows(SeatException.class, () ->
                seatService.lockSeat(1L, "A1", "U1"));
    }

    @Test
    void shouldNotAllowLockingWhenSeatNotInitialized() {

        when(seatRepository.findByShowIdAndSeatNumber(2L, "S1"))
                .thenReturn(Optional.empty());

        assertThrows(SeatException.class, () ->
                seatService.lockSeat(2L, "S1", "U1"));
    }

    @Test
    void shouldThrowExceptionWhenSeatNotFound() {

        when(seatRepository.findByShowIdAndSeatNumber(1L, "A1"))
                .thenReturn(Optional.empty());

        assertThrows(SeatException.class, () ->
                seatService.confirmSeat(1L, "A1"));
    }

    @Test
    void shouldInitializeSeatsForShow() {
        String result = seatService.setupSeatsForShow(1L, 3);

        assertEquals("Seats initialized for show 1", result);
        verify(seatRepository).deleteByShowId(1L);
        verify(seatRepository, times(3)).save(any(Seat.class));
    }

    @Test
    void shouldReturnSeatSummary() {
        when(seatRepository.countByShowId(1L)).thenReturn(10L);
        when(seatRepository.countByShowIdAndStatus(1L, SeatStatus.BOOKED)).thenReturn(4L);
        when(redisTemplate.keys("seat_lock:1:*")).thenReturn(Set.of("seat_lock:1:S1", "seat_lock:1:S2"));

        SeatSummaryResponse summary = seatService.getSeatSummary(1L);

        assertEquals(1L, summary.getShowId());
        assertEquals(10L, summary.getTotalSeats());
        assertEquals(4L, summary.getBookedSeats());
        assertEquals(6L, summary.getAvailableSeats());
        assertEquals(2L, summary.getLockedSeats());
        assertEquals(60, summary.getLockTtlSeconds());
    }
}
