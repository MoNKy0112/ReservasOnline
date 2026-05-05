package com.reservas.domain.model;

import java.time.Instant;
import java.util.UUID;

public class Resource {

    private UUID id;
    private String name;
    private String description;
    private ResourceType type;
    private Money pricePerSlot;
    private boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;
    private ResourceConfig config;

    public Resource() {}

    public Resource(UUID id, String name, String description, ResourceType type, Money pricePerSlot, boolean isActive) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.pricePerSlot = pricePerSlot;
        this.isActive = isActive;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public static Resource create(String name, String description, ResourceType type, Money pricePerSlot) {
        return new Resource(UUID.randomUUID(), name, description, type, pricePerSlot, true);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ResourceType getType() { return type; }
    public void setType(ResourceType type) { this.type = type; }
    public Money getPricePerSlot() { return pricePerSlot; }
    public void setPricePerSlot(Money pricePerSlot) { this.pricePerSlot = pricePerSlot; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public ResourceConfig getConfig() { return config; }
    public void setConfig(ResourceConfig config) { this.config = config; }
}
