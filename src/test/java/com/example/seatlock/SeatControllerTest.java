package com.example.seatlock;

import com.example.seatlock.controller.SeatController;
import com.example.seatlock.dto.SeatSummaryResponse;
import com.example.seatlock.service.SeatService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SeatController.class)
class SeatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SeatService seatService;

    @Test
    @DisplayName("lockSeat endpoint should delegate to service and return success message")
    void lockSeatEndpoint() throws Exception {
        given(seatService.lockSeat(anyLong(), anyString(), anyString()))
                .willReturn("Seat locked successfully");

        mockMvc.perform(post("/api/seats/1/lock")
                        .param("seatNumber", "A1")
                        .param("userId", "U1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Seat locked successfully"));
    }

    @Test
    @DisplayName("confirmSeat endpoint should delegate to service and return success message")
    void confirmSeatEndpoint() throws Exception {
        given(seatService.confirmSeat(anyLong(), anyString()))
                .willReturn("Seat booked successfully");

        mockMvc.perform(post("/api/seats/1/confirm")
                        .param("seatNumber", "A1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Seat booked successfully"));
    }

    @Test
    @DisplayName("setup endpoint should initialize seats for a show")
    void setupSeatsEndpoint() throws Exception {
        given(seatService.setupSeatsForShow(anyLong(), anyInt()))
                .willReturn("Seats initialized for show 1");

        mockMvc.perform(post("/api/seats/1/setup")
                        .param("totalSeats", "10"))
                .andExpect(status().isOk())
                .andExpect(content().string("Seats initialized for show 1"));
    }

    @Test
    @DisplayName("summary endpoint should return seat summary for a show")
    void summaryEndpoint() throws Exception {
        SeatSummaryResponse summary = new SeatSummaryResponse(1L, 10, 4, 6, 2, 60);
        given(seatService.getSeatSummary(anyLong()))
                .willReturn(summary);

        mockMvc.perform(get("/api/seats/1/summary"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"showId\":1,\"totalSeats\":10,\"bookedSeats\":4,\"availableSeats\":6,\"lockedSeats\":2,\"lockTtlSeconds\":60}"));
    }
}

