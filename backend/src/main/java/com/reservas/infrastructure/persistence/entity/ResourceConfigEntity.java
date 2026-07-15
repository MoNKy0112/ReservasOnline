package com.reservas.infrastructure.persistence.entity;

import com.reservas.domain.model.RemainderPolicy;
import jakarta.persistence.*;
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
    private int slotDurationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RemainderPolicy remainderPolicy;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public ResourceEntity getResource() { return resource; }
    public void setResource(ResourceEntity resource) { this.resource = resource; }
    public int getSlotDurationMinutes() { return slotDurationMinutes; }
    public void setSlotDurationMinutes(int slotDurationMinutes) { this.slotDurationMinutes = slotDurationMinutes; }
    public RemainderPolicy getRemainderPolicy() { return remainderPolicy; }
    public void setRemainderPolicy(RemainderPolicy remainderPolicy) { this.remainderPolicy = remainderPolicy; }
}
