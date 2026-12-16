package com.practical.paymentapplication.service;

import com.practical.paymentapplication.entity.PaymentStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.UUID;

@Component
public class MockPaymentGateway {

    @Value("${payment.simulation.result:SUCCEEDED}")
    private String simulationResult;

    public GatewayPaymentResult charge(
            Long orderId,
            BigDecimal amount) {

        if (amount == null || amount.signum() <= 0) {
            return new GatewayPaymentResult(
                    PaymentStatus.FAILED,
                    null,
                    "Invalid payment amount"
            );
        }

        if ("FAILED".equalsIgnoreCase(simulationResult)) {

            return new GatewayPaymentResult(
                    PaymentStatus.FAILED,
                    null,
                    "Simulated payment decline"
            );
        }

        String reference = "TXN-" + UUID.randomUUID();

        return new GatewayPaymentResult(
                PaymentStatus.SUCCEEDED,
                reference,
                null
        );
    }

    public record GatewayPaymentResult(
            PaymentStatus status,
            String providerReference,
            String failureReason
    ) {}
}