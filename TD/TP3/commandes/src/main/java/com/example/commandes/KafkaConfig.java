package com.example.commandes;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic commandesCreeesTopic() {
        return TopicBuilder.name("commandes-creees")
                .partitions(2)
                .replicas(1)
                .build();
    }
}