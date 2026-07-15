package com.reservas.domain.repository;

import com.reservas.domain.model.Resource;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResourceRepository {
    Optional<Resource> findById(UUID id);
    List<Resource> findAllActive();
    List<Resource> findAll();
    List<Resource> findByCreatedBy(UUID userId);
    Resource save(Resource resource);
}
