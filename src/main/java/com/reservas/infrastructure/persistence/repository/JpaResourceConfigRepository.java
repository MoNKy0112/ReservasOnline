package com.reservas.infrastructure.persistence.repository;

import com.reservas.domain.model.ResourceConfig;
import com.reservas.domain.repository.ResourceConfigRepository;
import com.reservas.infrastructure.persistence.entity.ResourceConfigEntity;
import com.reservas.infrastructure.persistence.entity.ResourceEntity;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaResourceConfigRepository implements ResourceConfigRepository {

    private final SpringDataResourceConfigRepository springData;
    private final SpringDataResourceRepository resourceRepo;

    public JpaResourceConfigRepository(SpringDataResourceConfigRepository springData,
                                        SpringDataResourceRepository resourceRepo) {
        this.springData = springData;
        this.resourceRepo = resourceRepo;
    }

    @Override
    public Optional<ResourceConfig> findByResourceId(UUID resourceId) {
        return springData.findByResourceId(resourceId).map(this::toDomain);
    }

    @Override
    public ResourceConfig save(ResourceConfig config) {
        ResourceConfigEntity entity = fromDomain(config);
        ResourceConfigEntity saved = springData.save(entity);
        return toDomain(saved);
    }

    private ResourceConfig toDomain(ResourceConfigEntity entity) {
        ResourceConfig config = new ResourceConfig();
        config.setId(entity.getId());
        config.setResourceId(entity.getResource().getId());
        config.setMinTime(entity.getMinTime());
        config.setMaxTime(entity.getMaxTime());
        config.setSlotDurationMinutes(entity.getSlotDurationMinutes());
        config.setAutoGenerateSlots(entity.isAutoGenerateSlots());
        config.setGenerateDaysAhead(entity.getGenerateDaysAhead());
        return config;
    }

    private ResourceConfigEntity fromDomain(ResourceConfig config) {
        ResourceConfigEntity entity = new ResourceConfigEntity();
        entity.setId(config.getId());
        ResourceEntity resource = resourceRepo.findById(config.getResourceId())
                .orElseThrow(() -> new IllegalArgumentException("Resource not found: " + config.getResourceId()));
        entity.setResource(resource);
        entity.setMinTime(config.getMinTime());
        entity.setMaxTime(config.getMaxTime());
        entity.setSlotDurationMinutes(config.getSlotDurationMinutes());
        entity.setAutoGenerateSlots(config.isAutoGenerateSlots());
        entity.setGenerateDaysAhead(config.getGenerateDaysAhead());
        return entity;
    }
}
