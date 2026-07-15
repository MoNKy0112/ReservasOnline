package com.reservas.presentation.controller;

import com.reservas.domain.model.*;
import com.reservas.application.service.ResourceService;
import com.reservas.application.service.ScheduleBlockService;
import com.reservas.presentation.dto.*;
import com.reservas.presentation.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final ResourceService resourceService;
    private final ScheduleBlockService scheduleBlockService;
    private final SecurityUtils securityUtils;

    public AdminController(ResourceService resourceService, ScheduleBlockService scheduleBlockService,
                           SecurityUtils securityUtils) {
        this.resourceService = resourceService;
        this.scheduleBlockService = scheduleBlockService;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/resources")
    public ResponseEntity<List<ResourceResponse>> getAllResources() {
        List<Resource> resources = resourceService.getAllResources();
        return ResponseEntity.ok(resources.stream()
                .map(r -> toResponse(r, true))
                .toList());
    }

    @PostMapping("/resources")
    public ResponseEntity<Void> createResource(@Valid @RequestBody CreateResourceRequest request) {
        Money price = new Money(request.pricePerSlot().amount(),
                request.pricePerSlot().currency() != null ? request.pricePerSlot().currency() : "COP");

        ResourceConfig config = null;
        List<ResourceSchedule> schedule = null;

        if (request.scheduleConfig() != null) {
            var sc = request.scheduleConfig();
            config = new ResourceConfig(null, sc.slotDurationMinutes(),
                    sc.remainderPolicy() != null ? sc.remainderPolicy() : RemainderPolicy.BLOCKED);

            if (sc.weeklySchedule() != null) {
                schedule = new ArrayList<>();
                for (var entry : sc.weeklySchedule()) {
                    schedule.add(new ResourceSchedule(null, entry.dayOfWeek(),
                            entry.openTime(), entry.closeTime(), entry.closed()));
                }
            }
        }

        UUID userId = securityUtils.getCurrentUserId();
        resourceService.createResource(request.name(), request.description(), request.type(), price, config, schedule, userId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PatchMapping("/resources/{id}")
    public ResponseEntity<ResourceResponse> updateResource(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateResourceRequest request) {
        Money price = null;
        if (request.pricePerSlot() != null) {
            price = new Money(request.pricePerSlot().amount(),
                    request.pricePerSlot().currency() != null ? request.pricePerSlot().currency() : "COP");
        }
        Resource updated = resourceService.updateResource(id, request.name(), request.description(),
                request.type(), price);
        return ResponseEntity.ok(toResponse(updated, false));
    }

    @PatchMapping("/resources/{id}/suspend")
    public ResponseEntity<ResourceResponse> toggleSuspend(@PathVariable UUID id) {
        Resource resource = resourceService.toggleActive(id);
        return ResponseEntity.ok(toResponse(resource, false));
    }

    @DeleteMapping("/resources/{id}")
    public ResponseEntity<Void> deleteResource(@PathVariable UUID id) {
        resourceService.toggleActive(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/resources/{id}/config")
    public ResponseEntity<Void> updateResourceConfig(@PathVariable UUID id) {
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

    private ResourceResponse toResponse(Resource r, boolean includeSchedule) {
        ResourceResponse.ResourceConfigResponse configResp = null;
        if (r.getConfig() != null) {
            ResourceConfig c = r.getConfig();
            configResp = new ResourceResponse.ResourceConfigResponse(c.getId(),
                    c.getSlotDurationMinutes(), c.getRemainderPolicy());
        }
        List<ResourceResponse.ScheduleResponse> scheduleResp = null;
        if (includeSchedule) {
            List<ResourceSchedule> schedule = resourceService.getScheduleByResourceId(r.getId());
            if (schedule != null && !schedule.isEmpty()) {
                scheduleResp = schedule.stream()
                        .map(s -> new ResourceResponse.ScheduleResponse(
                                s.getDayOfWeek(), s.getOpenTime(), s.getCloseTime(), s.isClosed()))
                        .toList();
            }
        }
        return new ResourceResponse(r.getId(), r.getName(), r.getDescription(), r.getType(),
                r.getPricePerSlot().amount(), r.getPricePerSlot().currency(), r.isActive(),
                configResp, scheduleResp, r.getCreatedAt(), r.getCreatedBy());
    }
}
