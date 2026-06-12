package com.reservas.infrastructure.persistence.repository;

import com.reservas.infrastructure.persistence.entity.TimeSlotEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface SpringDataTimeSlotRepository extends JpaRepository<TimeSlotEntity, UUID> {
    List<TimeSlotEntity> findByResourceIdAndDate(UUID resourceId, LocalDate date);
}
