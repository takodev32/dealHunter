package fr.dealhunter.catalog.deal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** DTO exposé par l'API : on n'expose jamais l'entité JPA directement. */
public record DealResponse(
        UUID id,
        String source,
        String title,
        String imageUrl,
        String affiliateUrl,
        String category,
        BigDecimal originalPrice,
        BigDecimal dealPrice,
        String currency,
        int discountPercent,
        Instant detectedAt
) {
    static DealResponse from(Deal d) {
        return new DealResponse(d.getId(), d.getSource(), d.getTitle(), d.getImageUrl(), d.getAffiliateUrl(),
                d.getCategory(), d.getOriginalPrice(), d.getDealPrice(), d.getCurrency(),
                d.getDiscountPercent(), d.getDetectedAt());
    }
}
