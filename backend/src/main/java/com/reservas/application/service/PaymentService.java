package com.reservas.application.service;

import com.reservas.domain.exception.DomainException;
import com.reservas.domain.model.*;
import com.reservas.domain.repository.PaymentGateway;
import com.reservas.domain.repository.PaymentRepository;
import com.reservas.domain.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final ReservationRepository reservationRepository;
    private final PaymentGatewayRouter gatewayRouter;

    public PaymentService(PaymentRepository paymentRepository,
                          ReservationRepository reservationRepository,
                          PaymentGatewayRouter gatewayRouter) {
        this.paymentRepository = paymentRepository;
        this.reservationRepository = reservationRepository;
        this.gatewayRouter = gatewayRouter;
    }

    @Transactional
    public PaymentGateway.CreateOrderResponse createPayment(UUID reservationId, PaymentProvider provider, String customerEmail) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new DomainException("RESERVATION_NOT_FOUND", "Reservation not found"));

        if (reservation.getStatus() != ReservationStatus.PENDING_PAYMENT) {
            throw new DomainException("INVALID_RESERVATION_FOR_PAYMENT",
                    "Reservation is not in PENDING_PAYMENT status");
        }

        if (paymentRepository.findByReservationId(reservationId).isPresent()) {
            throw new DomainException("PAYMENT_ALREADY_EXISTS", "A payment already exists for this reservation");
        }

        if (reservation.isExpired()) {
            throw new DomainException("PAYMENT_EXPIRED", "Payment window has expired");
        }

        String providerReference = provider.name() + "-" + UUID.randomUUID().toString().substring(0, 8);

        Payment payment = new Payment(reservationId, provider,
                reservation.getTotalPrice(), providerReference);
        payment = paymentRepository.save(payment);

        PaymentGateway gateway = gatewayRouter.route(provider);
        PaymentGateway.CreateOrderRequest request = new PaymentGateway.CreateOrderRequest(
                payment.getId(),
                providerReference,
                payment.getAmount(),
                payment.getCurrency(),
                customerEmail,
                "Reservation " + reservation.getId().toString().substring(0, 8)
        );

        PaymentGateway.CreateOrderResponse orderResponse = gateway.createOrder(request);

        log.info("Payment order created. Reference: {}, sessionId/redirect: {}",
                orderResponse.providerReference(), orderResponse.redirectUrl());

        return orderResponse;
    }

    @Transactional
    public Payment processWebhook(String providerReference, String transactionState,
                                  String response, String amount, String currency,
                                  String refPayco, String transactionId,
                                  String testRequest, String responseReason) {
        Payment payment = paymentRepository.findByProviderReference(providerReference)
                .orElseThrow(() -> new DomainException("PAYMENT_NOT_FOUND",
                        "Payment not found for reference: " + providerReference));

        if (payment.getStatus() == PaymentStatus.APPROVED) {
            log.info("Webhook already processed for reference: {} (idempotent)", providerReference);
            return payment;
        }

        log.info("Processing webhook: ref={}, state={}, response={}, txnId={}, reason={}",
                providerReference, transactionState, response, transactionId, responseReason);

        switch (response.toLowerCase()) {
            case "aceptada" -> {
                payment.approve();
                paymentRepository.save(payment);

                Reservation reservation = reservationRepository.findById(payment.getReservationId())
                        .orElseThrow(() -> new DomainException("RESERVATION_NOT_FOUND",
                                "Reservation not found for payment"));
                reservation.confirm();
                reservationRepository.save(reservation);

                log.info("Payment APPROVED for reservation: {}", reservation.getId());
            }
            case "rechazada", "fallida" -> {
                payment.reject();
                paymentRepository.save(payment);
                log.info("Payment REJECTED/FAILED for reference: {} - reason: {}",
                        providerReference, responseReason);
            }
            case "pendiente" -> {
                log.info("Payment PENDING for reference: {} - will await confirmation", providerReference);
            }
            default -> {
                log.warn("Unknown webhook response: {} for reference: {}", response, providerReference);
            }
        }

        return payment;
    }

    @Transactional(readOnly = true)
    public Payment getPayment(UUID id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new DomainException("PAYMENT_NOT_FOUND", "Payment not found"));
    }

    @Transactional(readOnly = true)
    public boolean verifyWebhookSignature(String signature, PaymentProvider provider, String... params) {
        PaymentGateway gateway = gatewayRouter.route(provider);
        return gateway.verifySignature(signature, params);
    }
}
