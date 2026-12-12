package fr.dealhunter.catalog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaErrorConfig {

    /**
     * 3 tentatives espacées d'1 s, puis le message est loggé et ignoré.
     * Étape suivante (semaine 2) : DeadLetterPublishingRecoverer vers "deals.detected.DLT".
     */
    @Bean
    DefaultErrorHandler kafkaErrorHandler() {
        return new DefaultErrorHandler(new FixedBackOff(1000L, 3L));
    }
}
