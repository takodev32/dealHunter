package fr.dealhunter.ingestion.config;

import fr.dealhunter.ingestion.IngestionProperties;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    /** Le producteur est propriétaire du topic. 3 partitions = jusqu'à 3 consommateurs en parallèle. */
    @Bean
    NewTopic dealsDetectedTopic(IngestionProperties props) {
        return TopicBuilder.name(props.topic())
                .partitions(3)
                .replicas(1)   // 3 en production (MSK)
                .build();
    }
}
