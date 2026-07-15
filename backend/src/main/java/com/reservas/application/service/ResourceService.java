package com.reservas.application.service;

import com.reservas.domain.exception.DomainException;
import com.reservas.domain.model.*;
import com.reservas.domain.repository.*;
import com.reservas.presentation.dto.AvailabilityResponse.SlotInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final ResourceConfigRepository configRepository;
    private final ResourceScheduleRepository scheduleRepository;
    private final ReservationRepository reservationRepository;
    private final ScheduleBlockRepository scheduleBlockRepository;

    public ResourceService(ResourceRepository resourceRepository,
                           ResourceConfigRepository configRepository,
                           ResourceScheduleRepository scheduleRepository,
                           ReservationRepository reservationRepository,
                           ScheduleBlockRepository scheduleBlockRepository) {
        this.resourceRepository = resourceRepository;
        this.configRepository = configRepository;
        this.scheduleRepository = scheduleRepository;
        this.reservationRepository = reservationRepository;
        this.scheduleBlockRepository = scheduleBlockRepository;
    }

    @Transactional
    public Resource createResource(String name, String description, ResourceType type,
                                   Money pricePerSlot, ResourceConfig config,
                                   List<ResourceSchedule> schedule, UUID createdBy) {
        Resource resource = Resource.create(name, description, type, pricePerSlot, createdBy);
        Resource saved = resourceRepository.save(resource);

        if (config != null) {
            config.setResourceId(saved.getId());
            configRepository.save(config);
            saved.setConfig(config);
        }

        if (schedule != null && !schedule.isEmpty()) {
            schedule.forEach(s -> s.setResourceId(saved.getId()));
            scheduleRepository.saveAll(schedule);
        }

        return saved;
    }

    @Transactional(readOnly = true)
    public List<Resource> getAllActiveResources() {
        return resourceRepository.findAllActive();
    }

    @Transactional(readOnly = true)
    public List<Resource> getAllResources() {
        return resourceRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<ResourceSchedule> getScheduleByResourceId(UUID resourceId) {
        return scheduleRepository.findByResourceId(resourceId);
    }

    @Transactional(readOnly = true)
    public ResourceConfig getConfigByResourceId(UUID resourceId) {
        return configRepository.findByResourceId(resourceId).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Resource> getResourcesByCreator(UUID userId) {
        return resourceRepository.findByCreatedBy(userId);
    }

    @Transactional(readOnly = true)
    public Resource getResource(UUID id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new DomainException("RESOURCE_NOT_FOUND", "Resource not found"));
    }

    @Transactional
    public Resource updateResource(UUID id, String name, String description, ResourceType type, Money pricePerSlot) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new DomainException("RESOURCE_NOT_FOUND", "Resource not found"));

        if (name != null && !name.isBlank()) resource.setName(name.trim());
        if (description != null) resource.setDescription(description.trim());
        if (type != null) resource.setType(type);
        if (pricePerSlot != null) resource.setPricePerSlot(pricePerSlot);

        return resourceRepository.save(resource);
    }

    @Transactional
    public void updateResourceConfigAndSchedule(UUID id, ResourceConfig config, List<ResourceSchedule> schedule) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new DomainException("RESOURCE_NOT_FOUND", "Resource not found"));

        if (config != null) {
            ResourceConfig existing = configRepository.findByResourceId(id).orElse(null);
            if (existing != null) {
                existing.setSlotDurationMinutes(config.getSlotDurationMinutes());
                existing.setRemainderPolicy(config.getRemainderPolicy());
                configRepository.save(existing);
            } else {
                config.setResourceId(id);
                configRepository.save(config);
            }
        }

        if (schedule != null && !schedule.isEmpty()) {
            LocalDate today = LocalDate.now();
            List<Reservation> futureReservations = reservationRepository.findByResourceIdAndDateAfter(id, today)
                    .stream()
                    .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED)
                    .toList();

            List<String> conflicts = new ArrayList<>();
            for (Reservation r : futureReservations) {
                DayOfWeek dow = r.getDate().getDayOfWeek();
                ResourceSchedule newSched = schedule.stream()
                        .filter(s -> s.getDayOfWeek() == dow)
                        .findFirst()
                        .orElse(null);

                if (newSched == null || newSched.isClosed()) {
                    conflicts.add(r.getDate() + " " + r.getStartTime() + "-" + r.getEndTime()
                            + " — el día " + dow + " ahora está cerrado");
                } else if (r.getStartTime().isBefore(newSched.getOpenTime())
                        || r.getEndTime().isAfter(newSched.getCloseTime())) {
                    conflicts.add(r.getDate() + " " + r.getStartTime() + "-" + r.getEndTime()
                            + " — fuera del nuevo horario " + newSched.getOpenTime() + "-" + newSched.getCloseTime());
                }
            }

            if (!conflicts.isEmpty()) {
                throw new DomainException("SCHEDULE_CONFLICT",
                        "No se puede cambiar el horario: " + String.join("; ", conflicts));
            }

            scheduleRepository.deleteByResourceId(id);
            schedule.forEach(s -> s.setResourceId(id));
            scheduleRepository.saveAll(schedule);
        }
    }

    @Transactional
    public Resource toggleActive(UUID id) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new DomainException("RESOURCE_NOT_FOUND", "Resource not found"));
        resource.setActive(!resource.isActive());
        return resourceRepository.save(resource);
    }

    @Transactional(readOnly = true)
    public List<SlotInfo> getAvailability(UUID resourceId, LocalDate date, String filterStatus) {
        resourceRepository.findById(resourceId)
                .orElseThrow(() -> new DomainException("RESOURCE_NOT_FOUND", "Resource not found"));

        ResourceConfig config = configRepository.findByResourceId(resourceId).orElse(null);
        if (config == null) return List.of();

        DayOfWeek dow = date.getDayOfWeek();
        ResourceSchedule schedule = scheduleRepository.findByResourceIdAndDayOfWeek(resourceId, dow).orElse(null);
        if (schedule == null || schedule.isClosed()) return List.of();

        List<SlotInfo> result = new ArrayList<>();
        LocalTime current = schedule.getOpenTime();
        int slotDuration = config.getSlotDurationMinutes();
        LocalTime closeTime = schedule.getCloseTime();

        while (current.plusMinutes(slotDuration).isBefore(closeTime)
                || current.plusMinutes(slotDuration).equals(closeTime)) {
            LocalTime end = current.plusMinutes(slotDuration);
            addSlot(result, resourceId, date, current, end);
            current = end;
        }

        if (current.isBefore(closeTime) && config.getRemainderPolicy() == RemainderPolicy.AVAILABLE) {
            addSlot(result, resourceId, date, current, closeTime);
        }

        if (filterStatus != null) {
            result = result.stream()
                    .filter(s -> s.status().equalsIgnoreCase(filterStatus))
                    .collect(Collectors.toList());
        }

        return result;
    }

    private void addSlot(List<SlotInfo> result, UUID resourceId, LocalDate date, LocalTime start, LocalTime end) {
        List<Reservation> confirmed = reservationRepository.findByResourceIdAndDate(resourceId, date)
                .stream()
                .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED
                        || (r.getStatus() == ReservationStatus.PENDING_PAYMENT && !r.isExpired()))
                .toList();

        List<ScheduleBlock> blocks = scheduleBlockRepository.findByResourceIdAndDate(resourceId, date);

        boolean hasConflict = confirmed.stream()
                .anyMatch(r -> r.overlapsWith(date, start, end));
        boolean hasBlock = blocks.stream()
                .anyMatch(b -> b.overlapsWith(date, start, end));

        String blockReason = null;
        if (hasBlock) {
            blockReason = blocks.stream()
                    .filter(b -> b.overlapsWith(date, start, end))
                    .findFirst()
                    .map(b -> b.getReason().name())
                    .orElse(null);
        }

        String status = hasConflict ? "OCCUPIED" : hasBlock ? "BLOCKED" : "AVAILABLE";
        result.add(new SlotInfo(start, end, status, blockReason));
    }
}
