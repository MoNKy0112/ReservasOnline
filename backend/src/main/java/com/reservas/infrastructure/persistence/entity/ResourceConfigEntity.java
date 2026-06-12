package com.reservas.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "resource_configs")
public class ResourceConfigEntity {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resource_id", nullable = false)
    private ResourceEntity resource;

    @Column(nullable = false)
    private LocalTime minTime;

    @Column(nullable = false)
    private LocalTime maxTime;

    @Column(nullable = false)
    private int slotDurationMinutes;

    @Column(nullable = false)
    private boolean autoGenerateSlots;

    @Column(nullable = false)
    private int generateDaysAhead;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public ResourceEntity getResource() { return resource; }
    public void setResource(ResourceEntity resource) { this.resource = resource; }
    public LocalTime getMinTime() { return minTime; }
    public void setMinTime(LocalTime minTime) { this.minTime = minTime; }
    public LocalTime getMaxTime() { return maxTime; }
    public void setMaxTime(LocalTime maxTime) { this.maxTime = maxTime; }
    public int getSlotDurationMinutes() { return slotDurationMinutes; }
    public void setSlotDurationMinutes(int slotDurationMinutes) { this.slotDurationMinutes = slotDurationMinutes; }
    public boolean isAutoGenerateSlots() { return autoGenerateSlots; }
    public void setAutoGenerateSlots(boolean autoGenerateSlots) { this.autoGenerateSlots = autoGenerateSlots; }
    public int getGenerateDaysAhead() { return generateDaysAhead; }
    public void setGenerateDaysAhead(int generateDaysAhead) { this.generateDaysAhead = generateDaysAhead; }
}
