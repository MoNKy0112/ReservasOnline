package com.reservas.domain.model;

import java.util.UUID;

public class ResourceConfig {

    private UUID id;
    private UUID resourceId;
    private int slotDurationMinutes;
    private RemainderPolicy remainderPolicy;

    public ResourceConfig() {}

    public ResourceConfig(UUID resourceId, int slotDurationMinutes, RemainderPolicy remainderPolicy) {
        this.id = UUID.randomUUID();
        this.resourceId = resourceId;
        this.slotDurationMinutes = slotDurationMinutes;
        this.remainderPolicy = remainderPolicy;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getResourceId() { return resourceId; }
    public void setResourceId(UUID resourceId) { this.resourceId = resourceId; }
    public int getSlotDurationMinutes() { return slotDurationMinutes; }
    public void setSlotDurationMinutes(int slotDurationMinutes) { this.slotDurationMinutes = slotDurationMinutes; }
    public RemainderPolicy getRemainderPolicy() { return remainderPolicy; }
    public void setRemainderPolicy(RemainderPolicy remainderPolicy) { this.remainderPolicy = remainderPolicy; }
}
