package com.example.seatlock.controller;

import com.example.seatlock.dto.SeatSummaryResponse;
import com.example.seatlock.service.SeatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/seats")
@RequiredArgsConstructor
public class SeatController {

    private final SeatService seatService;

    @PostMapping("/{showId}/lock")
    public String lockSeat(@PathVariable Long showId,
                           @RequestParam String seatNumber,
                           @RequestParam String userId) {
        return seatService.lockSeat(showId, seatNumber, userId);
    }

    @PostMapping("/{showId}/confirm")
    public String confirmSeat(@PathVariable Long showId,
                              @RequestParam String seatNumber) {
        return seatService.confirmSeat(showId, seatNumber);
    }

    @PostMapping("/{showId}/setup")
    public String setupSeats(@PathVariable Long showId,
                             @RequestParam int totalSeats) {
        return seatService.setupSeatsForShow(showId, totalSeats);
    }

    @GetMapping("/{showId}/summary")
    public SeatSummaryResponse getSeatSummary(@PathVariable Long showId) {
        return seatService.getSeatSummary(showId);
    }
}
