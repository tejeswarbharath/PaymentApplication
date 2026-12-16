package com.practical.paymentapplication.service;

import com.practical.paymentapplication.dto.event.PaymentRequestedEvent;
import com.practical.paymentapplication.dto.event.PaymentResultEvent;
import com.practical.paymentapplication.entity.Payment;
import com.practical.paymentapplication.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final MockPaymentGateway paymentGateway;

    public PaymentService(
            PaymentRepository paymentRepository,
            MockPaymentGateway paymentGateway) {

        this.paymentRepository = paymentRepository;
        this.paymentGateway = paymentGateway;
    }

    @Transactional
    public PaymentResultEvent processPayment(
            PaymentRequestedEvent event) {

        // STEP 1: Check whether payment was already processed.

        var existingPayment =
                paymentRepository.findByOrderId(event.orderId());

        if (existingPayment.isPresent()) {

            Payment existing = existingPayment.get();

            // Idempotency: never charge the same order again.

            return createResult(
                    event,
                    existing
            );
        }

        // STEP 2: Validate amount.

        if (event.amount() == null ||
                event.amount().signum() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid payment amount for order "
                            + event.orderId()
            );
        }

        // STEP 3: Process payment through mock gateway.

        MockPaymentGateway.GatewayPaymentResult gatewayResult =
                paymentGateway.charge(
                        event.orderId(),
                        event.amount()
                );

        // STEP 4: Persist payment transaction.

        Payment payment = new Payment();

        payment.setOrderId(event.orderId());

        payment.setRequestEventId(event.eventId());

        payment.setCustomerId(event.customerId());

        payment.setAmount(event.amount());

        payment.setStatus(gatewayResult.status());

        payment.setProviderReference(
                gatewayResult.providerReference()
        );

        payment.setFailureReason(
                gatewayResult.failureReason()
        );

        payment.setProcessedAt(Instant.now());

        Payment saved = paymentRepository.saveAndFlush(payment);

        // STEP 5: Return result event.

        return createResult(event, saved);
    }

    private PaymentResultEvent createResult(
            PaymentRequestedEvent event,
            Payment payment) {

        return new PaymentResultEvent(

                event.eventId(),

                1,

                payment.getOrderId(),

                payment.getId(),

                payment.getStatus().name(),

                payment.getFailureReason(),

                payment.getProcessedAt()

        );
    }
}