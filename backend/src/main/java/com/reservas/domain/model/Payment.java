package com.reservas.domain.model;

import java.time.Instant;
import java.util.UUID;

public class Payment {

    private UUID id;
    private UUID reservationId;
    private PaymentProvider provider;
    private String providerReference;
    private Money amount;
    private String currency;
    private PaymentStatus status;
    private Instant paidAt;
    private Instant createdAt;

    public Payment() {}

    public Payment(UUID reservationId, PaymentProvider provider, Money amount, String providerReference) {
        this.id = UUID.randomUUID();
        this.reservationId = reservationId;
        this.provider = provider;
        this.providerReference = providerReference;
        this.amount = amount;
        this.currency = amount.currency();
        this.status = PaymentStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public void approve() {
        if (this.status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Only pending payments can be approved");
        }
        this.status = PaymentStatus.APPROVED;
        this.paidAt = Instant.now();
    }

    public void reject() {
        if (this.status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Only pending payments can be rejected");
        }
        this.status = PaymentStatus.REJECTED;
    }

    public void refund() {
        if (this.status != PaymentStatus.APPROVED) {
            throw new IllegalStateException("Only approved payments can be refunded");
        }
        this.status = PaymentStatus.REFUNDED;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getReservationId() { return reservationId; }
    public void setReservationId(UUID reservationId) { this.reservationId = reservationId; }
    public PaymentProvider getProvider() { return provider; }
    public void setProvider(PaymentProvider provider) { this.provider = provider; }
    public String getProviderReference() { return providerReference; }
    public void setProviderReference(String providerReference) { this.providerReference = providerReference; }
    public Money getAmount() { return amount; }
    public void setAmount(Money amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }
    public Instant getPaidAt() { return paidAt; }
    public void setPaidAt(Instant paidAt) { this.paidAt = paidAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
