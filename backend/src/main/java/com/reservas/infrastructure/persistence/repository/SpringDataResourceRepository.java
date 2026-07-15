package com.reservas.infrastructure.persistence.repository;

import com.reservas.infrastructure.persistence.entity.ResourceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SpringDataResourceRepository extends JpaRepository<ResourceEntity, UUID> {
    List<ResourceEntity> findByIsActiveTrue();
    List<ResourceEntity> findByCreatedBy(UUID createdBy);
}
