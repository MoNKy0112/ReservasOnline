package com.reservas.presentation.controller;

import com.reservas.domain.model.Payment;
import com.reservas.application.service.PaymentService;
import com.reservas.presentation.dto.PaymentResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(
            @RequestParam(required = false) String x_ref_paygate,
            @RequestParam(required = false) String x_transaction_state,
            @RequestParam(required = false) String x_amount,
            @RequestParam(required = false) String x_currency_code) {

        if (x_ref_paygate == null) {
            return ResponseEntity.badRequest().body("Missing reference");
        }

        paymentService.processWebhook(
                x_ref_paygate,
                x_transaction_state != null ? x_transaction_state : "Pendiente",
                x_amount != null ? x_amount : "0",
                x_currency_code != null ? x_currency_code : "COP");

        return ResponseEntity.ok("OK");
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<PaymentResponse> getPaymentStatus(@PathVariable UUID id) {
        Payment payment = paymentService.getPayment(id);
        return ResponseEntity.ok(toResponse(payment));
    }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(
                p.getId(), p.getReservationId(), p.getProvider().name(),
                p.getProviderReference(),
                new PaymentResponse.MoneyResponse(p.getAmount().amount(), p.getAmount().currency()),
                p.getStatus(), p.getPaidAt(), p.getCreatedAt());
    }
}
