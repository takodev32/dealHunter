package fr.dealhunter.ingestion;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param topic            topic Kafka de sortie
 * @param minDiscountPercent remise minimale pour qu'un produit soit considéré comme "bon plan"
 */
@ConfigurationProperties(prefix = "dealhunter.ingestion")
public record IngestionProperties(String topic, int minDiscountPercent) { }
