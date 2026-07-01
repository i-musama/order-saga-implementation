package com.ordersaga.commerce.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    NewTopic stockReserveRequestedTopic() {
        return TopicBuilder.name("stock.reserve.requested").partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic stockReservedTopic() {
        return TopicBuilder.name("stock.reserved").partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic stockRejectedTopic() {
        return TopicBuilder.name("stock.rejected").partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic paymentProcessRequestedTopic() {
        return TopicBuilder.name("payment.process.requested").partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic paymentCapturedTopic() {
        return TopicBuilder.name("payment.captured").partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic paymentDeclinedTopic() {
        return TopicBuilder.name("payment.declined").partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic purchaseConfirmedTopic() {
        return TopicBuilder.name("purchase.confirmed").partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic purchaseFailedTopic() {
        return TopicBuilder.name("purchase.failed").partitions(1).replicas(1).build();
    }
}
