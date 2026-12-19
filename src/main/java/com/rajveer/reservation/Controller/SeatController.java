package com.rajveer.reservation.Controller;


import com.rajveer.reservation.Component.Seat;
import com.rajveer.reservation.Service.DatabaseSeatService;
import com.rajveer.reservation.Service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
@RestController
@RequestMapping("/shows/{showId}/seats")
public class SeatController {
    private final DatabaseSeatService seats;

    public SeatController(DatabaseSeatService seats) {
        this.seats = seats;
    }

    @GetMapping
    public List<SeatView> getSeats(@PathVariable("showId") long showId) {
        List<SeatView> views = new ArrayList<>();
        for (var row : seats.getSeats(showId)) {
            views.add(new SeatView(row.seatNo(), row.status()));
        }
        return views;
    }

    @PostMapping("/{seatNo}/hold")
    public ResponseEntity<Void> holdRequest(
            @PathVariable("showId") long showId,
            @PathVariable("seatNo") String seatNo,
            @RequestBody HoldRecord request) {
        boolean held = seats.holdSeatInDB(showId, seatNo, request.customerId());
        return held ? ResponseEntity.noContent().build()
                : ResponseEntity.status(409).build();
    }

    @PostMapping("/{seatNo}/confirm")
    public ResponseEntity<Void> confirm(
            @PathVariable("showId") long showId,
            @PathVariable("seatNo") String seatNo,
            @RequestBody HoldRecord request) {
        boolean confirmed = seats.confirmSeatInDB(seatNo, showId, request.customerId());
        return confirmed ? ResponseEntity.noContent().build()
                : ResponseEntity.status(409).build();
    }
}