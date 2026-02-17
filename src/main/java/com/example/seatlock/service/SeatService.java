package com.example.seatlock.service;

import com.example.seatlock.dto.Seat;
import com.example.seatlock.dto.SeatSummaryResponse;
import com.example.seatlock.enums.SeatStatus;
import com.example.seatlock.exceptions.SeatException;
import com.example.seatlock.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;
    private final StringRedisTemplate redisTemplate;

    private static final String LOCK_PREFIX = "seat_lock:";

    public String lockSeat(Long showId, String seatNumber, String userId) {

        String key = LOCK_PREFIX + showId + ":" + seatNumber;

        // Seat must be initialized in the database first (via setup).
        Seat existingSeat = seatRepository.findByShowIdAndSeatNumber(showId, seatNumber)
                .orElseThrow(() -> new SeatException("Seat not initialized"));

        if (existingSeat.getStatus() == SeatStatus.BOOKED) {
            throw new SeatException("Seat already booked");
        }

        Boolean locked = redisTemplate.opsForValue()
                .setIfAbsent(key, userId, 60, TimeUnit.SECONDS);

        if (Boolean.FALSE.equals(locked)) {
            throw new SeatException("Seat already locked");
        }

        return "Seat locked successfully";
    }

    @Transactional
    public String confirmSeat(Long showId, String seatNumber) {

        String key = LOCK_PREFIX + showId + ":" + seatNumber;

        String lockOwner = redisTemplate.opsForValue().get(key);

        if (lockOwner == null) {
            throw new SeatException("Seat is not locked");
        }

        Seat seat = seatRepository.findByShowIdAndSeatNumber(showId, seatNumber)
                .orElseThrow(() -> new SeatException("Seat not found"));

        if (seat.getStatus() == SeatStatus.BOOKED) {
            throw new SeatException("Seat already booked");
        }

        seat.setStatus(SeatStatus.BOOKED);
        seatRepository.save(seat);

        redisTemplate.delete(key);

        return "Seat booked successfully";
    }

    @Transactional
    public String setupSeatsForShow(Long showId, int totalSeats) {
        if (totalSeats <= 0) {
            throw new SeatException("Total seats must be positive");
        }

        // Reset existing seats for this show (simple approach for demo purposes).
        seatRepository.deleteByShowId(showId);

        for (int i = 1; i <= totalSeats; i++) {
            Seat seat = new Seat();
            seat.setShowId(showId);
            seat.setSeatNumber("S" + i);
            seat.setStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);
        }

        return "Seats initialized for show " + showId;
    }

    @Transactional(readOnly = true)
    public SeatSummaryResponse getSeatSummary(Long showId) {
        long total = seatRepository.countByShowId(showId);
        long booked = seatRepository.countByShowIdAndStatus(showId, SeatStatus.BOOKED);
        long available = total - booked;

        long locked = 0;
        var keys = redisTemplate.keys(LOCK_PREFIX + showId + ":*");
        if (keys != null) {
            locked = keys.size();
        }

        return new SeatSummaryResponse(showId, total, booked, available, locked, 60);
    }
}
