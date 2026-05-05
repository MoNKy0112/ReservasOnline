package com.reservas.infrastructure.persistence.repository;

import com.reservas.infrastructure.persistence.entity.ResourceConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataResourceConfigRepository extends JpaRepository<ResourceConfigEntity, UUID> {
    Optional<ResourceConfigEntity> findByResourceId(UUID resourceId);
}
