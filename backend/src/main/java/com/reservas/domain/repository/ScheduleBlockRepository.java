package com.reservas.domain.repository;

import com.reservas.domain.model.ScheduleBlock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScheduleBlockRepository {
    Optional<ScheduleBlock> findById(UUID id);
    List<ScheduleBlock> findByResourceIdAndDate(UUID resourceId, LocalDate date);
    List<ScheduleBlock> findByResourceId(UUID resourceId);
    ScheduleBlock save(ScheduleBlock block);
    void deleteById(UUID id);
}
