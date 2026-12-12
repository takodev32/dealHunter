package fr.dealhunter.ingestion.event;

import java.math.BigDecimal;
import java.time.Instant;

/** Contrat de l'événement "deals.detected" côté producteur. */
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
