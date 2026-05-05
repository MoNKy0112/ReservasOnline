package com.reservas.infrastructure.persistence.repository;

import com.reservas.infrastructure.persistence.entity.ScheduleBlockEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface SpringDataScheduleBlockRepository extends JpaRepository<ScheduleBlockEntity, UUID> {
    List<ScheduleBlockEntity> findByResourceIdAndDate(UUID resourceId, LocalDate date);
    List<ScheduleBlockEntity> findByResourceId(UUID resourceId);
}
