package fr.dealhunter.catalog.deal;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "deal",
       uniqueConstraints = @UniqueConstraint(name = "uk_deal_source_external", columnNames = {"source", "external_id"}))
public class Deal {

    @Id
    private UUID id;

    @Column(nullable = false, length = 50)
    private String source;

    @Column(name = "external_id", nullable = false, length = 100)
    private String externalId;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(name = "image_url", length = 1000)
    private String imageUrl;

    @Column(name = "affiliate_url", nullable = false, length = 2000)
    private String affiliateUrl;

    @Column(length = 100)
    private String category;

    @Column(name = "original_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal originalPrice;

    @Column(name = "deal_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal dealPrice;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "discount_percent", nullable = false)
    private int discountPercent;

    @Column(name = "detected_at", nullable = false)
    private Instant detectedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected Deal() { }

    public static Deal create(String source, String externalId) {
        Deal d = new Deal();
        d.id = UUID.randomUUID();
        d.source = source;
        d.externalId = externalId;
        return d;
    }

    /** Met à jour les données variables d'une offre (prix, titre…). */
    public void refresh(String title, String imageUrl, String affiliateUrl, String category,
                        BigDecimal originalPrice, BigDecimal dealPrice, String currency, Instant detectedAt) {
        this.title = title;
        this.imageUrl = imageUrl;
        this.affiliateUrl = affiliateUrl;
        this.category = category;
        this.originalPrice = originalPrice;
        this.dealPrice = dealPrice;
        this.currency = currency;
        this.discountPercent = computeDiscount(originalPrice, dealPrice);
        if (this.detectedAt == null) this.detectedAt = detectedAt;
        this.updatedAt = Instant.now();
    }

    static int computeDiscount(BigDecimal original, BigDecimal deal) {
        if (original.signum() <= 0) return 0;
        var discount = original.subtract(deal)
                .multiply(BigDecimal.valueOf(100))
                .divide(original, 0, java.math.RoundingMode.HALF_UP)
                .intValue();
        return Math.max(0, discount);
    }

    public UUID getId() { return id; }
    public String getSource() { return source; }
    public String getExternalId() { return externalId; }
    public String getTitle() { return title; }
    public String getImageUrl() { return imageUrl; }
    public String getAffiliateUrl() { return affiliateUrl; }
    public String getCategory() { return category; }
    public BigDecimal getOriginalPrice() { return originalPrice; }
    public BigDecimal getDealPrice() { return dealPrice; }
    public String getCurrency() { return currency; }
    public int getDiscountPercent() { return discountPercent; }
    public Instant getDetectedAt() { return detectedAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
