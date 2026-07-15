package com.reservas.domain.repository;

import com.reservas.domain.model.ResourceSchedule;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResourceScheduleRepository {
    List<ResourceSchedule> findByResourceId(UUID resourceId);
    Optional<ResourceSchedule> findByResourceIdAndDayOfWeek(UUID resourceId, DayOfWeek dayOfWeek);
    List<ResourceSchedule> saveAll(List<ResourceSchedule> schedules);
    void deleteByResourceId(UUID resourceId);
}
