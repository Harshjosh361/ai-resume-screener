package com.screening.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Kafka configuration class.
 * Creates the required Kafka topics on application startup.
 */
@Configuration
public class KafkaConfig {

    @Value("${app.kafka.topic.resume-events}")
    private String resumeEventsTopic;

    @Bean
    public NewTopic resumeEventsTopic() {
        return TopicBuilder.name(resumeEventsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
