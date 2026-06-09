package com.reservas.presentation.controller;

import com.reservas.domain.model.Payment;
import com.reservas.domain.repository.PaymentGateway;
import com.reservas.application.service.PaymentService;
import com.reservas.presentation.dto.CreatePaymentRequest;
import com.reservas.presentation.dto.PaymentResponse;
import com.reservas.presentation.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final SecurityUtils securityUtils;

    public PaymentController(PaymentService paymentService, SecurityUtils securityUtils) {
        this.paymentService = paymentService;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    public ResponseEntity<CreatePaymentResponse> createPayment(@Valid @RequestBody CreatePaymentRequest request) {
        PaymentGateway.CreateOrderResponse order = paymentService.createPayment(
                request.reservationId(), request.provider(), request.customerEmail());
        return ResponseEntity.ok(new CreatePaymentResponse(order.providerReference(), order.redirectUrl()));
    }

    record CreatePaymentResponse(String sessionId, String redirectUrl) {}
}
