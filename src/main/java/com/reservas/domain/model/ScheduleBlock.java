package com.reservas.domain.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class ScheduleBlock {

    private UUID id;
    private UUID resourceId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private BlockReason reason;
    private Instant createdAt;

    public ScheduleBlock() {}

    public ScheduleBlock(UUID resourceId, LocalDate date, LocalTime startTime, LocalTime endTime, BlockReason reason) {
        this.id = UUID.randomUUID();
        this.resourceId = resourceId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reason = reason;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getResourceId() { return resourceId; }
    public void setResourceId(UUID resourceId) { this.resourceId = resourceId; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public BlockReason getReason() { return reason; }
    public void setReason(BlockReason reason) { this.reason = reason; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public boolean overlapsWith(LocalDate otherDate, LocalTime otherStart, LocalTime otherEnd) {
        if (!this.date.equals(otherDate)) return false;
        return this.startTime.isBefore(otherEnd) && otherStart.isBefore(this.endTime);
    }
}
