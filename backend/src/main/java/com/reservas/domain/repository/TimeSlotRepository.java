package com.reservas.domain.repository;

import com.reservas.domain.model.TimeSlot;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TimeSlotRepository {
    List<TimeSlot> findByResourceIdAndDate(UUID resourceId, LocalDate date);
    List<TimeSlot> saveAll(List<TimeSlot> slots);
    TimeSlot save(TimeSlot slot);
}
