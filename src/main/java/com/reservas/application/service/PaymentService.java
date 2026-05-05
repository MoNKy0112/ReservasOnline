package com.reservas.application.service;

import com.reservas.domain.exception.DomainException;
import com.reservas.domain.model.Payment;
import com.reservas.domain.model.PaymentStatus;
import com.reservas.domain.model.Reservation;
import com.reservas.domain.model.ReservationStatus;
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

    public PaymentService(PaymentRepository paymentRepository, ReservationRepository reservationRepository) {
        this.paymentRepository = paymentRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public Payment processWebhook(String providerReference, String transactionState, String amount, String currency) {
        Payment payment = paymentRepository.findByProviderReference(providerReference)
                .orElseThrow(() -> new DomainException("PAYMENT_NOT_FOUND", "Payment not found for reference: " + providerReference));

        if (payment.getStatus() == PaymentStatus.APPROVED) {
            log.info("Webhook already processed for reference: {}", providerReference);
            return payment;
        }

        if ("Aceptada".equalsIgnoreCase(transactionState)) {
            payment.approve();
            paymentRepository.save(payment);

            Reservation reservation = reservationRepository.findById(payment.getReservationId())
                    .orElseThrow(() -> new DomainException("RESERVATION_NOT_FOUND", "Reservation not found"));
            reservation.confirm();
            reservationRepository.save(reservation);

            log.info("Payment approved for reservation: {}", reservation.getId());
        } else if ("Rechazada".equalsIgnoreCase(transactionState)) {
            payment.reject();
            paymentRepository.save(payment);
            log.info("Payment rejected for reference: {}", providerReference);
        }

        return payment;
    }

    @Transactional(readOnly = true)
    public Payment getPayment(UUID id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new DomainException("PAYMENT_NOT_FOUND", "Payment not found"));
    }
}
