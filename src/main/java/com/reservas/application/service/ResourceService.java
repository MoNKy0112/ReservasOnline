package com.reservas.application.service;

import com.reservas.domain.exception.DomainException;
import com.reservas.domain.model.*;
import com.reservas.domain.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final ResourceConfigRepository configRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final ReservationRepository reservationRepository;
    private final ScheduleBlockRepository scheduleBlockRepository;

    public ResourceService(ResourceRepository resourceRepository,
                           ResourceConfigRepository configRepository,
                           TimeSlotRepository timeSlotRepository,
                           ReservationRepository reservationRepository,
                           ScheduleBlockRepository scheduleBlockRepository) {
        this.resourceRepository = resourceRepository;
        this.configRepository = configRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.reservationRepository = reservationRepository;
        this.scheduleBlockRepository = scheduleBlockRepository;
    }

    @Transactional
    public Resource createResource(String name, String description, ResourceType type,
                                   Money pricePerSlot, ResourceConfig config) {
        Resource resource = Resource.create(name, description, type, pricePerSlot);
        Resource saved = resourceRepository.save(resource);

        if (config != null) {
            config.setResourceId(saved.getId());
            configRepository.save(config);
            saved.setConfig(config);

            if (config.isAutoGenerateSlots()) {
                generateSlots(saved.getId(), config);
            }
        }

        return saved;
    }

    @Transactional
    public Resource updateConfig(UUID resourceId, ResourceConfig newConfig) {
        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new DomainException("RESOURCE_NOT_FOUND", "Resource not found"));

        ResourceConfig existing = configRepository.findByResourceId(resourceId)
                .orElseThrow(() -> new DomainException("CONFIG_NOT_FOUND", "Resource config not found"));

        existing.setMinTime(newConfig.getMinTime());
        existing.setMaxTime(newConfig.getMaxTime());
        existing.setSlotDurationMinutes(newConfig.getSlotDurationMinutes());
        existing.setAutoGenerateSlots(newConfig.isAutoGenerateSlots());
        existing.setGenerateDaysAhead(newConfig.getGenerateDaysAhead());
        configRepository.save(existing);
        resource.setConfig(existing);

        if (newConfig.isAutoGenerateSlots()) {
            generateSlots(resourceId, existing);
        }

        return resource;
    }

    @Transactional(readOnly = true)
    public List<Resource> getAllActiveResources() {
        return resourceRepository.findAllActive();
    }

    @Transactional(readOnly = true)
    public Resource getResource(UUID id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new DomainException("RESOURCE_NOT_FOUND", "Resource not found"));
    }

    @Transactional(readOnly = true)
    public Map<String, String> getAvailability(UUID resourceId, LocalDate date) {
        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new DomainException("RESOURCE_NOT_FOUND", "Resource not found"));

        List<TimeSlot> slots = timeSlotRepository.findByResourceIdAndDate(resourceId, date);
        List<Reservation> confirmed = reservationRepository.findByResourceIdAndDate(resourceId, date)
                .stream()
                .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED)
                .toList();
        List<ScheduleBlock> blocks = scheduleBlockRepository.findByResourceIdAndDate(resourceId, date);

        Map<String, String> availability = new LinkedHashMap<>();
        for (TimeSlot slot : slots) {
            String key = slot.getStartTime() + "-" + slot.getEndTime();
            boolean isOccupied = confirmed.stream()
                    .anyMatch(r -> r.overlapsWith(date, slot.getStartTime(), slot.getEndTime()));
            boolean isBlocked = blocks.stream()
                    .anyMatch(b -> b.overlapsWith(date, slot.getStartTime(), slot.getEndTime()));

            if (isBlocked) {
                availability.put(key, "BLOCKED");
            } else if (isOccupied) {
                availability.put(key, "OCCUPIED");
            } else {
                availability.put(key, "AVAILABLE");
            }
        }
        return availability;
    }

    private void generateSlots(UUID resourceId, ResourceConfig config) {
        List<TimeSlot> slots = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int day = 0; day < config.getGenerateDaysAhead(); day++) {
            LocalDate date = today.plusDays(day);
            LocalTime current = config.getMinTime();

            while (current.plusMinutes(config.getSlotDurationMinutes()).isBefore(config.getMaxTime()) ||
                   current.plusMinutes(config.getSlotDurationMinutes()).equals(config.getMaxTime())) {
                LocalTime end = current.plusMinutes(config.getSlotDurationMinutes());
                slots.add(new TimeSlot(resourceId, date, current, end));
                current = end;
            }
        }

        timeSlotRepository.saveAll(slots);
    }
}
