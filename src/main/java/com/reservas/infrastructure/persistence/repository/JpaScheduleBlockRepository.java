package com.reservas.infrastructure.persistence.repository;

import com.reservas.domain.model.ScheduleBlock;
import com.reservas.domain.repository.ScheduleBlockRepository;
import com.reservas.infrastructure.persistence.entity.ScheduleBlockEntity;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaScheduleBlockRepository implements ScheduleBlockRepository {

    private final SpringDataScheduleBlockRepository springData;

    public JpaScheduleBlockRepository(SpringDataScheduleBlockRepository springData) {
        this.springData = springData;
    }

    @Override
    public Optional<ScheduleBlock> findById(UUID id) {
        return springData.findById(id).map(this::toDomain);
    }

    @Override
    public List<ScheduleBlock> findByResourceIdAndDate(UUID resourceId, LocalDate date) {
        return springData.findByResourceIdAndDate(resourceId, date).stream().map(this::toDomain).toList();
    }

    @Override
    public List<ScheduleBlock> findByResourceId(UUID resourceId) {
        return springData.findByResourceId(resourceId).stream().map(this::toDomain).toList();
    }

    @Override
    public ScheduleBlock save(ScheduleBlock block) {
        return toDomain(springData.save(fromDomain(block)));
    }

    @Override
    public void deleteById(UUID id) {
        springData.deleteById(id);
    }

    private ScheduleBlock toDomain(ScheduleBlockEntity entity) {
        ScheduleBlock block = new ScheduleBlock();
        block.setId(entity.getId());
        block.setResourceId(entity.getResourceId());
        block.setDate(entity.getDate());
        block.setStartTime(entity.getStartTime());
        block.setEndTime(entity.getEndTime());
        block.setReason(entity.getReason());
        block.setCreatedAt(entity.getCreatedAt());
        return block;
    }

    private ScheduleBlockEntity fromDomain(ScheduleBlock block) {
        ScheduleBlockEntity entity = new ScheduleBlockEntity();
        entity.setId(block.getId());
        entity.setResourceId(block.getResourceId());
        entity.setDate(block.getDate());
        entity.setStartTime(block.getStartTime());
        entity.setEndTime(block.getEndTime());
        entity.setReason(block.getReason());
        entity.setCreatedAt(block.getCreatedAt());
        return entity;
    }
}
