package com.reservas.presentation.controller;

import com.reservas.domain.model.Reservation;
import com.reservas.application.service.ReservationService;
import com.reservas.presentation.dto.CreateReservationRequest;
import com.reservas.presentation.dto.ReservationResponse;
import com.reservas.presentation.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final SecurityUtils securityUtils;

    public ReservationController(ReservationService reservationService, SecurityUtils securityUtils) {
        this.reservationService = reservationService;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody CreateReservationRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        Reservation reservation = reservationService.createReservation(
                userId, request.resourceId(), request.date(),
                request.startTime(), request.endTime());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(reservation));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservation(@PathVariable UUID id) {
        Reservation reservation = reservationService.getReservation(id);
        return ResponseEntity.ok(toResponse(reservation));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ReservationResponse>> getMyReservations() {
        UUID userId = securityUtils.getCurrentUserId();
        List<Reservation> reservations = reservationService.getUserReservations(userId);
        return ResponseEntity.ok(reservations.stream().map(this::toResponse).toList());
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable UUID id) {
        UUID userId = securityUtils.getCurrentUserId();
        Reservation cancelled = reservationService.cancelReservation(id, userId);
        return ResponseEntity.ok(toResponse(cancelled));
    }

    private ReservationResponse toResponse(Reservation r) {
        return new ReservationResponse(
                r.getId(), r.getResourceId(), null, r.getUserId(),
                r.getDate(), r.getStartTime(), r.getEndTime(),
                r.getStatus(),
                new ReservationResponse.MoneyResponse(r.getTotalPrice().amount(), r.getTotalPrice().currency()),
                r.getExpiresAt(), r.getCreatedAt());
    }
}
