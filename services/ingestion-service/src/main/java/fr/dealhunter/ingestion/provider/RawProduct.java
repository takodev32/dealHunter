package fr.dealhunter.ingestion.provider;

import java.math.BigDecimal;

/** Produit tel que renvoyé par un partenaire, avant filtrage. */
public record RawProduct(
        String externalId,
        String title,
        String imageUrl,
        String affiliateUrl,
        String category,
        BigDecimal originalPrice,
        BigDecimal currentPrice,
        String currency
) {
    public int discountPercent() {
        if (originalPrice.signum() <= 0) return 0;
        return originalPrice.subtract(currentPrice)
                .multiply(BigDecimal.valueOf(100))
                .divide(originalPrice, 0, java.math.RoundingMode.HALF_UP)
                .intValue();
    }
}
