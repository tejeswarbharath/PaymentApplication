package com.practical.paymentapplication.config;

import com.practical.paymentapplication.dto.event.PaymentResultEvent;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class PaymentKafkaProducerConfig {

    @Bean
    public ProducerFactory<String, PaymentResultEvent>
    paymentResultProducerFactory() {

        Map<String, Object> properties = new HashMap<>();

        properties.put(
                "bootstrap.servers",
                "localhost:9092"
        );

        return new DefaultKafkaProducerFactory<>(
                properties,
                new StringSerializer(),
                new JacksonJsonSerializer<PaymentResultEvent>()
                        .noTypeInfo()
        );
    }

    @Bean
    public KafkaTemplate<String, PaymentResultEvent>
    paymentResultKafkaTemplate() {

        return new KafkaTemplate<>(
                paymentResultProducerFactory()
        );
    }
}