package com.reservas.presentation.controller;

import com.reservas.domain.model.Payment;
import com.reservas.domain.model.PaymentProvider;
import com.reservas.domain.repository.PaymentGateway;
import com.reservas.application.service.PaymentGatewayRouter;
import com.reservas.application.service.PaymentService;
import com.reservas.presentation.dto.CreatePaymentRequest;
import com.reservas.presentation.dto.PaymentResponse;
import com.reservas.presentation.util.SecurityUtils;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService paymentService;
    private final SecurityUtils securityUtils;
    private final PaymentGatewayRouter gatewayRouter;

    public PaymentController(PaymentService paymentService,
                             SecurityUtils securityUtils,
                             PaymentGatewayRouter gatewayRouter) {
        this.paymentService = paymentService;
        this.securityUtils = securityUtils;
        this.gatewayRouter = gatewayRouter;
    }

    @PostMapping
    public ResponseEntity<CreatePaymentResponse> createPayment(@Valid @RequestBody CreatePaymentRequest request) {
        PaymentGateway.CreateOrderResponse order = paymentService.createPayment(
                request.reservationId(), request.provider(), request.customerEmail());
        return ResponseEntity.ok(new CreatePaymentResponse(order.redirectUrl(), order.redirectUrl(), order.test()));
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(@RequestParam Map<String, String> params) {
        log.debug("ePayco webhook received with {} params", params.size());

        String xRefPayco = params.get("x_ref_payco");
        String xIdInvoice = params.get("x_id_invoice");
        String xTransactionId = params.get("x_transaction_id");
        String xTransactionState = params.getOrDefault("x_transaction_state", "Pendiente");
        String xResponse = params.getOrDefault("x_response", xTransactionState);
        String xAmount = params.getOrDefault("x_amount", "0");
        String xCurrencyCode = params.getOrDefault("x_currency_code", "COP");
        String xSignature = params.get("x_signature");
        String xTestRequest = params.get("x_test_request");
        String xResponseReason = params.getOrDefault("x_response_reason_text", "");

        if (xIdInvoice == null && xRefPayco == null) {
            log.warn("Webhook missing both x_id_invoice and x_ref_payco");
            return ResponseEntity.badRequest().body("Missing reference");
        }

        String providerReference = xIdInvoice != null ? xIdInvoice : xRefPayco;

        PaymentGateway gateway = gatewayRouter.route(PaymentProvider.EPAYCO);

        if (xSignature != null && !xSignature.isBlank()) {
            boolean signatureValid = gateway.verifySignature(xSignature,
                    xRefPayco, xTransactionId, xAmount, xCurrencyCode);
            if (!signatureValid) {
                log.warn("Invalid ePayco signature for ref: {} (possible fraud attempt)", providerReference);
                return ResponseEntity.status(400).body("Invalid signature");
            }
            log.debug("ePayco signature verified for ref: {}", providerReference);
        } else {
            log.warn("Webhook without signature for ref: {}", providerReference);
        }

        paymentService.processWebhook(
                providerReference, xTransactionState, xResponse, xAmount, xCurrencyCode,
                xRefPayco, xTransactionId, xTestRequest, xResponseReason);

        return ResponseEntity.ok("OK");
    }

    @PostMapping("/response")
    public ResponseEntity<Map<String, String>> handleResponse(@RequestParam Map<String, String> params) {
        String refPayco = params.get("ref_payco");
        log.info("Payment response redirect received. ref_payco={}", refPayco);
        return ResponseEntity.ok(params);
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

    record CreatePaymentResponse(String sessionId, String redirectUrl, boolean test) {}
}
