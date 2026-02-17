package com.example.seatlock.repository;

import com.example.seatlock.dto.Seat;
import com.example.seatlock.enums.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    Optional<Seat> findByShowIdAndSeatNumber(Long showId, String seatNumber);

    List<Seat> findAllByShowId(Long showId);

    long countByShowId(Long showId);

    long countByShowIdAndStatus(Long showId, SeatStatus status);

    void deleteByShowId(Long showId);
}
