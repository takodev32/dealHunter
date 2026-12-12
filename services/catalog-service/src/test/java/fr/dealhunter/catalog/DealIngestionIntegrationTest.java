package fr.dealhunter.catalog;

import fr.dealhunter.catalog.deal.DealRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.kafka.core.KafkaTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * Test d'intégration de bout en bout : vrai Kafka + vrai PostgreSQL (Testcontainers).
 * Vérifie qu'un événement publié est stocké une seule fois, même rejoué.
 */
@SpringBootTest
@Testcontainers
class DealIngestionIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Container
    @ServiceConnection
    static KafkaContainer kafka = new KafkaContainer("apache/kafka:4.1.0");

    @Autowired
    KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    DealRepository repository;

    @Test
    void storesDealOnceEvenWhenEventIsReplayed() {
        String json = """
                {"source":"mock","externalId":"P-1","title":"Casque Bluetooth",
                 "imageUrl":"https://example.com/p1.jpg","affiliateUrl":"https://example.com/aff/p1",
                 "category":"audio","originalPrice":100.00,"dealPrice":60.00,"currency":"EUR",
                 "detectedAt":"2026-12-11T10:00:00Z"}
                """;

        kafkaTemplate.send("deals.detected", "mock:P-1", json);
        kafkaTemplate.send("deals.detected", "mock:P-1", json); // rejeu

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {
            var deal = repository.findBySourceAndExternalId("mock", "P-1");
            assertThat(deal).isPresent();
            assertThat(deal.get().getDiscountPercent()).isEqualTo(40);
        });
        assertThat(repository.count()).isEqualTo(1);
    }
}
