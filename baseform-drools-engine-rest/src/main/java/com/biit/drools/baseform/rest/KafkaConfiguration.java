package com.biit.drools.baseform.rest;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@ConditionalOnExpression("${spring.kafka.enabled:false}")
public class KafkaConfiguration {

    private static final int PARTITIONS = 10;
    private static final int REPLICAS = 1;


    /**
     * With AdminClient from Kafka, the topics are generated programmatically as a bean.
     *
     * @return The Topic.
     */
    @Bean
    public NewTopic createSendTopic(@Value("${spring.kafka.send.topic:}") String sendTopic) {
        return TopicBuilder.name(sendTopic)
                .partitions(PARTITIONS)
                .replicas(REPLICAS)
                .build();
    }

}
