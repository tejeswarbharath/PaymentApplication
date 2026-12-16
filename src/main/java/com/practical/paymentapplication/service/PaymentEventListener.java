package com.practical.paymentapplication.service;

import com.practical.paymentapplication.dto.event.PaymentRequestedEvent;
import com.practical.paymentapplication.dto.event.PaymentResultEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
public class PaymentEventListener {

    private static final Logger log =
            LoggerFactory.getLogger(PaymentEventListener.class);

    private static final String RESULT_TOPIC =
            "payment-results-topic";

    private final PaymentService paymentService;

    private final KafkaTemplate<String, PaymentResultEvent> kafkaTemplate;

    public PaymentEventListener(
            PaymentService paymentService,
            KafkaTemplate<String, PaymentResultEvent> kafkaTemplate) {

        this.paymentService = paymentService;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(
            topics = "payment-requests-topic",
            groupId = "payment-request-group",
            containerFactory =
                    "paymentRequestedKafkaListenerContainerFactory"
    )
    public void processPayment(PaymentRequestedEvent event)
            throws Exception {

        log.info(
                "Payment request received. Order ID: {}, Amount: {}",
                event.orderId(),
                event.amount()
        );

        // PaymentService transaction commits before returning.

        PaymentResultEvent result =
                paymentService.processPayment(event);

        log.info(
                "Payment processed. Order ID: {}, Status: {}",
                result.orderId(),
                result.status()
        );

        // Send result to Order Service.

        kafkaTemplate.send(
                RESULT_TOPIC,
                result.orderId().toString(),
                result
        ).get(10, TimeUnit.SECONDS);

        log.info(
                "Payment result published for order {}",
                result.orderId()
        );
    }
}