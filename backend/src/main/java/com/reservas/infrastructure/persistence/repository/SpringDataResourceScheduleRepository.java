package com.reservas.infrastructure.persistence.repository;

import com.reservas.infrastructure.persistence.entity.ResourceScheduleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataResourceScheduleRepository extends JpaRepository<ResourceScheduleEntity, UUID> {
    List<ResourceScheduleEntity> findByResourceId(UUID resourceId);
    Optional<ResourceScheduleEntity> findByResourceIdAndDayOfWeek(UUID resourceId, DayOfWeek dayOfWeek);
    void deleteByResourceId(UUID resourceId);
}
