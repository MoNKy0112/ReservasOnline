package com.reservas.domain.model;

import java.time.LocalTime;
import java.util.UUID;

public class ResourceConfig {

    private UUID id;
    private UUID resourceId;
    private LocalTime minTime;
    private LocalTime maxTime;
    private int slotDurationMinutes;
    private boolean autoGenerateSlots;
    private int generateDaysAhead;

    public ResourceConfig() {}

    public ResourceConfig(UUID resourceId, LocalTime minTime, LocalTime maxTime,
                          int slotDurationMinutes, boolean autoGenerateSlots, int generateDaysAhead) {
        this.id = UUID.randomUUID();
        this.resourceId = resourceId;
        this.minTime = minTime;
        this.maxTime = maxTime;
        this.slotDurationMinutes = slotDurationMinutes;
        this.autoGenerateSlots = autoGenerateSlots;
        this.generateDaysAhead = generateDaysAhead;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getResourceId() { return resourceId; }
    public void setResourceId(UUID resourceId) { this.resourceId = resourceId; }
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
