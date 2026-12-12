package fr.dealhunter.catalog.event;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Contrat de l'événement "deals.detected" côté consommateur.
 * Chaque service possède sa propre copie du contrat (pas de module partagé = pas de couplage de build).
 * Étape suivante : Avro + Schema Registry pour versionner le contrat.
 */
public record DealDetectedEvent(
        String source,
        String externalId,
        String title,
        String imageUrl,
        String affiliateUrl,
        String category,
        BigDecimal originalPrice,
        BigDecimal dealPrice,
        String currency,
        Instant detectedAt
) { }
