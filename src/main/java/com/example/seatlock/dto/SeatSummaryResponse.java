package com.example.seatlock.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SeatSummaryResponse {

    private Long showId;
    private long totalSeats;
    private long bookedSeats;
    private long availableSeats;
    private long lockedSeats;
    private int lockTtlSeconds;
}

