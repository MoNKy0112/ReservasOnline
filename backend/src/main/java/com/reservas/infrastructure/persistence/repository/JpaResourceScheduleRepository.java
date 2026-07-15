package com.reservas.infrastructure.persistence.repository;

import com.reservas.domain.model.ResourceSchedule;
import com.reservas.domain.repository.ResourceScheduleRepository;
import com.reservas.infrastructure.persistence.entity.ResourceEntity;
import com.reservas.infrastructure.persistence.entity.ResourceScheduleEntity;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaResourceScheduleRepository implements ResourceScheduleRepository {

    private final SpringDataResourceScheduleRepository springData;
    private final SpringDataResourceRepository resourceRepo;

    public JpaResourceScheduleRepository(SpringDataResourceScheduleRepository springData,
                                          SpringDataResourceRepository resourceRepo) {
        this.springData = springData;
        this.resourceRepo = resourceRepo;
    }

    @Override
    public List<ResourceSchedule> findByResourceId(UUID resourceId) {
        return springData.findByResourceId(resourceId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<ResourceSchedule> findByResourceIdAndDayOfWeek(UUID resourceId, DayOfWeek dayOfWeek) {
        return springData.findByResourceIdAndDayOfWeek(resourceId, dayOfWeek)
                .map(this::toDomain);
    }

    @Override
    public List<ResourceSchedule> saveAll(List<ResourceSchedule> schedules) {
        List<ResourceScheduleEntity> entities = schedules.stream().map(this::fromDomain).toList();
        return springData.saveAll(entities).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deleteByResourceId(UUID resourceId) {
        springData.deleteByResourceId(resourceId);
    }

    private ResourceSchedule toDomain(ResourceScheduleEntity entity) {
        ResourceSchedule schedule = new ResourceSchedule();
        schedule.setId(entity.getId());
        schedule.setResourceId(entity.getResource().getId());
        schedule.setDayOfWeek(entity.getDayOfWeek());
        schedule.setOpenTime(entity.getOpenTime());
        schedule.setCloseTime(entity.getCloseTime());
        schedule.setClosed(entity.isClosed());
        return schedule;
    }

    private ResourceScheduleEntity fromDomain(ResourceSchedule schedule) {
        ResourceScheduleEntity entity = new ResourceScheduleEntity();
        entity.setId(schedule.getId());
        ResourceEntity resource = resourceRepo.findById(schedule.getResourceId())
                .orElseThrow(() -> new IllegalArgumentException("Resource not found: " + schedule.getResourceId()));
        entity.setResource(resource);
        entity.setDayOfWeek(schedule.getDayOfWeek());
        entity.setOpenTime(schedule.getOpenTime());
        entity.setCloseTime(schedule.getCloseTime());
        entity.setClosed(schedule.isClosed());
        return entity;
    }
}
