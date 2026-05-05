package com.reservas.presentation.controller;

import com.reservas.domain.model.*;
import com.reservas.application.service.ResourceService;
import com.reservas.presentation.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/resources")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping
    public ResponseEntity<List<ResourceResponse>> getAllResources() {
        List<Resource> resources = resourceService.getAllActiveResources();
        return ResponseEntity.ok(resources.stream().map(this::toResponse).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResourceResponse> getResource(@PathVariable UUID id) {
        Resource resource = resourceService.getResource(id);
        return ResponseEntity.ok(toResponse(resource));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<AvailabilityResponse> getAvailability(
            @PathVariable UUID id,
            @RequestParam LocalDate date) {
        var availability = resourceService.getAvailability(id, date);
        return ResponseEntity.ok(new AvailabilityResponse(id.toString(), date.toString(), availability));
    }

    private ResourceResponse toResponse(Resource r) {
        ResourceResponse.ResourceConfigResponse configResp = null;
        if (r.getConfig() != null) {
            ResourceConfig c = r.getConfig();
            configResp = new ResourceResponse.ResourceConfigResponse(
                    c.getId(), c.getMinTime(), c.getMaxTime(),
                    c.getSlotDurationMinutes(), c.isAutoGenerateSlots(), c.getGenerateDaysAhead());
        }
        return new ResourceResponse(
                r.getId(), r.getName(), r.getDescription(), r.getType(),
                r.getPricePerSlot().amount(), r.getPricePerSlot().currency(),
                r.isActive(), configResp, r.getCreatedAt());
    }
}
