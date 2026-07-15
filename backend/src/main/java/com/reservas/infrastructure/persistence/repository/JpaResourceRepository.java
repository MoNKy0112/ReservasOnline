package com.reservas.infrastructure.persistence.repository;

import com.reservas.domain.model.Money;
import com.reservas.domain.model.Resource;
import com.reservas.domain.model.ResourceConfig;
import com.reservas.domain.repository.ResourceRepository;
import com.reservas.infrastructure.persistence.entity.ResourceConfigEntity;
import com.reservas.infrastructure.persistence.entity.ResourceEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaResourceRepository implements ResourceRepository {

    private final SpringDataResourceRepository springData;
    private final SpringDataResourceConfigRepository configRepository;

    public JpaResourceRepository(SpringDataResourceRepository springData,
                                  SpringDataResourceConfigRepository configRepository) {
        this.springData = springData;
        this.configRepository = configRepository;
    }

    @Override
    public Optional<Resource> findById(UUID id) {
        return springData.findById(id).map(this::toDomain);
    }

    @Override
    public List<Resource> findAllActive() {
        return springData.findByIsActiveTrue().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Resource> findAll() {
        return springData.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Resource> findByCreatedBy(UUID userId) {
        return springData.findByCreatedBy(userId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Resource save(Resource resource) {
        ResourceEntity entity = fromDomain(resource);
        ResourceEntity saved = springData.save(entity);
        return toDomain(saved);
    }

    private Resource toDomain(ResourceEntity entity) {
        Resource resource = new Resource();
        resource.setId(entity.getId());
        resource.setName(entity.getName());
        resource.setDescription(entity.getDescription());
        resource.setType(entity.getType());
        resource.setPricePerSlot(new Money(entity.getPriceAmount(), entity.getPriceCurrency()));
        resource.setActive(entity.isActive());
        resource.setCreatedBy(entity.getCreatedBy());
        resource.setCreatedAt(entity.getCreatedAt());
        resource.setUpdatedAt(entity.getUpdatedAt());

        if (entity.getConfig() != null) {
            ResourceConfigEntity ce = entity.getConfig();
            ResourceConfig config = new ResourceConfig();
            config.setId(ce.getId());
            config.setResourceId(entity.getId());
            config.setSlotDurationMinutes(ce.getSlotDurationMinutes());
            config.setRemainderPolicy(ce.getRemainderPolicy());
            resource.setConfig(config);
        }
        return resource;
    }

    private ResourceEntity fromDomain(Resource resource) {
        ResourceEntity entity = new ResourceEntity();
        entity.setId(resource.getId());
        entity.setName(resource.getName());
        entity.setDescription(resource.getDescription());
        entity.setType(resource.getType());
        entity.setPricePerSlot(resource.getPricePerSlot());
        entity.setActive(resource.isActive());
        entity.setCreatedBy(resource.getCreatedBy());
        entity.setCreatedAt(resource.getCreatedAt());
        entity.setUpdatedAt(resource.getUpdatedAt());

        if (resource.getConfig() != null) {
            ResourceConfig config = resource.getConfig();
            ResourceConfigEntity ce = new ResourceConfigEntity();
            ce.setId(config.getId());
            ce.setResource(entity);
            entity.setConfig(ce);
            ce.setSlotDurationMinutes(config.getSlotDurationMinutes());
            ce.setRemainderPolicy(config.getRemainderPolicy());
        }
        return entity;
    }
}
