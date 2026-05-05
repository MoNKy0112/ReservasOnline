package com.reservas.presentation.controller;

import com.reservas.domain.model.*;
import com.reservas.application.service.ResourceService;
import com.reservas.application.service.ScheduleBlockService;
import com.reservas.presentation.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final ResourceService resourceService;
    private final ScheduleBlockService scheduleBlockService;

    public AdminController(ResourceService resourceService, ScheduleBlockService scheduleBlockService) {
        this.resourceService = resourceService;
        this.scheduleBlockService = scheduleBlockService;
    }

    @PostMapping("/resources")
    public ResponseEntity<ResourceResponse> createResource(@Valid @RequestBody CreateResourceRequest request) {
        ResourceConfig config = null;
        if (request.config() != null) {
            var c = request.config();
            config = new ResourceConfig(
                    null, c.minTime(), c.maxTime(),
                    c.slotDurationMinutes() != null ? c.slotDurationMinutes() : 60,
                    c.autoGenerateSlots() != null && c.autoGenerateSlots(),
                    c.generateDaysAhead() != null ? c.generateDaysAhead() : 30);
        }

        Money price = new Money(request.pricePerSlot().amount(),
                request.pricePerSlot().currency() != null ? request.pricePerSlot().currency() : "COP");

        Resource resource = resourceService.createResource(
                request.name(), request.description(), request.type(), price, config);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/resources/{id}/config")
    public ResponseEntity<Void> updateResourceConfig(
            @PathVariable UUID id,
            @Valid @RequestBody CreateResourceRequest.ResourceConfigRequest request) {
        ResourceConfig config = new ResourceConfig(
                null, request.minTime(), request.maxTime(),
                request.slotDurationMinutes() != null ? request.slotDurationMinutes() : 60,
                request.autoGenerateSlots() != null && request.autoGenerateSlots(),
                request.generateDaysAhead() != null ? request.generateDaysAhead() : 30);
        resourceService.updateConfig(id, config);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/resources/{id}/blocks")
    public ResponseEntity<Void> createBlock(
            @PathVariable UUID id,
            @Valid @RequestBody CreateBlockRequest request) {
        scheduleBlockService.createBlock(id, request.date(), request.startTime(), request.endTime(), request.reason());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/resources/{resourceId}/blocks/{blockId}")
    public ResponseEntity<Void> deleteBlock(@PathVariable UUID resourceId, @PathVariable UUID blockId) {
        scheduleBlockService.deleteBlock(blockId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reservations")
    public ResponseEntity<List<ReservationResponse>> getAllReservations() {
        return ResponseEntity.ok(List.of());
    }
}
