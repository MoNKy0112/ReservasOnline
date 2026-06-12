package com.reservas.infrastructure.persistence.repository;

import com.reservas.domain.model.TimeSlot;
import com.reservas.domain.repository.TimeSlotRepository;
import com.reservas.infrastructure.persistence.entity.TimeSlotEntity;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public class JpaTimeSlotRepository implements TimeSlotRepository {

    private final SpringDataTimeSlotRepository springData;

    public JpaTimeSlotRepository(SpringDataTimeSlotRepository springData) {
        this.springData = springData;
    }

    @Override
    public List<TimeSlot> findByResourceIdAndDate(UUID resourceId, LocalDate date) {
        return springData.findByResourceIdAndDate(resourceId, date).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<TimeSlot> saveAll(List<TimeSlot> slots) {
        List<TimeSlotEntity> entities = slots.stream().map(this::fromDomain).toList();
        return springData.saveAll(entities).stream().map(this::toDomain).toList();
    }

    @Override
    public TimeSlot save(TimeSlot slot) {
        return toDomain(springData.save(fromDomain(slot)));
    }

    private TimeSlot toDomain(TimeSlotEntity entity) {
        TimeSlot slot = new TimeSlot();
        slot.setId(entity.getId());
        slot.setResourceId(entity.getResourceId());
        slot.setDate(entity.getDate());
        slot.setStartTime(entity.getStartTime());
        slot.setEndTime(entity.getEndTime());
        slot.setBlocked(entity.isBlocked());
        return slot;
    }

    private TimeSlotEntity fromDomain(TimeSlot slot) {
        TimeSlotEntity entity = new TimeSlotEntity();
        entity.setId(slot.getId());
        entity.setResourceId(slot.getResourceId());
        entity.setDate(slot.getDate());
        entity.setStartTime(slot.getStartTime());
        entity.setEndTime(slot.getEndTime());
        entity.setBlocked(slot.isBlocked());
        return entity;
    }
}
