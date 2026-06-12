package com.reservas.domain.repository;

import com.reservas.domain.model.Money;
import com.reservas.domain.model.PaymentProvider;

import java.util.UUID;

public interface PaymentGateway {
    CreateOrderResponse createOrder(CreateOrderRequest request);
    boolean verifySignature(String signature, String... params);
    boolean supports(PaymentProvider provider);

    record CreateOrderRequest(
            UUID paymentId,
            String providerReference,
            Money amount,
            String currency,
            String customerEmail,
            String description
    ) {}

    record CreateOrderResponse(
            String providerReference,
            String redirectUrl,
            boolean test
    ) {}
}
