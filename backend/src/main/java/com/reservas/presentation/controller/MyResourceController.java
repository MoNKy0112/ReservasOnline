package com.reservas.presentation.controller;

import com.reservas.application.service.ResourceService;
import com.reservas.domain.model.*;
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
@RequestMapping("/api/v1/my/resources")
public class MyResourceController {

    private final ResourceService resourceService;
    private final SecurityUtils securityUtils;

    public MyResourceController(ResourceService resourceService, SecurityUtils securityUtils) {
        this.resourceService = resourceService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    public ResponseEntity<List<ResourceResponse>> getMyResources() {
        UUID userId = securityUtils.getCurrentUserId();
        List<Resource> resources = resourceService.getResourcesByCreator(userId);
        return ResponseEntity.ok(resources.stream()
                .map(r -> toResponse(r))
                .toList());
    }

    @PostMapping
    public ResponseEntity<Void> createResource(@Valid @RequestBody CreateResourceRequest request) {
        UUID userId = securityUtils.getCurrentUserId();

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

        resourceService.createResource(request.name(), request.description(), request.type(), price, config, schedule, userId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ResourceResponse> updateResource(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateResourceRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        Resource existing = resourceService.getResource(id);

        if (!existing.getCreatedBy().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Money price = null;
        if (request.pricePerSlot() != null) {
            price = new Money(request.pricePerSlot().amount(),
                    request.pricePerSlot().currency() != null ? request.pricePerSlot().currency() : "COP");
        }
        Resource updated = resourceService.updateResource(id, request.name(), request.description(),
                request.type(), price);
        return ResponseEntity.ok(toResponse(updated));
    }

    @PatchMapping("/{id}/suspend")
    public ResponseEntity<ResourceResponse> toggleSuspend(@PathVariable UUID id) {
        UUID userId = securityUtils.getCurrentUserId();
        Resource existing = resourceService.getResource(id);

        if (!existing.getCreatedBy().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Resource resource = resourceService.toggleActive(id);
        return ResponseEntity.ok(toResponse(resource));
    }

    @PatchMapping("/{id}/config")
    public ResponseEntity<Void> updateResourceConfig(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateResourceConfigRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        Resource existing = resourceService.getResource(id);

        if (!existing.getCreatedBy().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        ResourceConfig config = null;
        List<ResourceSchedule> schedule = null;

        if (request.slotDurationMinutes() != null || request.remainderPolicy() != null) {
            ResourceConfig existingConfig = existing.getConfig();
            int slotDur = request.slotDurationMinutes() != null
                    ? request.slotDurationMinutes() : (existingConfig != null ? existingConfig.getSlotDurationMinutes() : 60);
            RemainderPolicy pol = request.remainderPolicy() != null
                    ? request.remainderPolicy() : (existingConfig != null ? existingConfig.getRemainderPolicy() : RemainderPolicy.BLOCKED);
            config = new ResourceConfig(existingConfig != null ? existingConfig.getId() : null, slotDur, pol);
        }

        if (request.weeklySchedule() != null) {
            schedule = new ArrayList<>();
            for (var entry : request.weeklySchedule()) {
                schedule.add(new ResourceSchedule(null, entry.dayOfWeek(),
                        entry.openTime(), entry.closeTime(), entry.closed()));
            }
        }

        resourceService.updateResourceConfigAndSchedule(id, config, schedule);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResource(@PathVariable UUID id) {
        UUID userId = securityUtils.getCurrentUserId();
        Resource existing = resourceService.getResource(id);

        if (!existing.getCreatedBy().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        resourceService.toggleActive(id);
        return ResponseEntity.ok().build();
    }

    private ResourceResponse toResponse(Resource r) {
        ResourceResponse.ResourceConfigResponse configResp = null;
        if (r.getConfig() != null) {
            ResourceConfig c = r.getConfig();
            configResp = new ResourceResponse.ResourceConfigResponse(c.getId(),
                    c.getSlotDurationMinutes(), c.getRemainderPolicy());
        }
        List<ResourceResponse.ScheduleResponse> scheduleResp = null;
        List<ResourceSchedule> schedule = resourceService.getScheduleByResourceId(r.getId());
        if (schedule != null && !schedule.isEmpty()) {
            scheduleResp = schedule.stream()
                    .map(s -> new ResourceResponse.ScheduleResponse(
                            s.getDayOfWeek(), s.getOpenTime(), s.getCloseTime(), s.isClosed()))
                    .toList();
        }
        return new ResourceResponse(r.getId(), r.getName(), r.getDescription(), r.getType(),
                r.getPricePerSlot().amount(), r.getPricePerSlot().currency(), r.isActive(),
                configResp, scheduleResp, r.getCreatedAt(), r.getCreatedBy());
    }
}
