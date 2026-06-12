package com.reservas.domain.repository;

import com.reservas.domain.model.ResourceConfig;
import java.util.Optional;
import java.util.UUID;

public interface ResourceConfigRepository {
    Optional<ResourceConfig> findByResourceId(UUID resourceId);
    ResourceConfig save(ResourceConfig config);
}
