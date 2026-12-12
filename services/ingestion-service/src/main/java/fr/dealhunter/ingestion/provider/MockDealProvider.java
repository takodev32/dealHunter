package fr.dealhunter.ingestion.provider;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

/**
 * Fournisseur factice pour développer sans clé d'API.
 * Remplacé en semaine 2 par AliExpressDealProvider (API AliExpress Portals).
 */
@Component
@ConditionalOnProperty(name = "dealhunter.providers.mock.enabled", havingValue = "true", matchIfMissing = true)
public class MockDealProvider implements DealProvider {

    private static final List<String> CATEGORIES = List.of("audio", "maison", "gaming", "sport", "informatique");

    @Override
    public String source() {
        return "mock";
    }

    @Override
    public List<RawProduct> fetchProducts() {
        var rnd = ThreadLocalRandom.current();
        return IntStream.rangeClosed(1, 30).mapToObj(i -> {
            BigDecimal original = BigDecimal.valueOf(rnd.nextInt(20, 400)).setScale(2, RoundingMode.HALF_UP);
            BigDecimal current = original.multiply(BigDecimal.valueOf(rnd.nextDouble(0.3, 1.0)))
                    .setScale(2, RoundingMode.HALF_UP);
            String category = CATEGORIES.get(i % CATEGORIES.size());
            return new RawProduct(
                    "MOCK-" + i,
                    "Produit démo " + i + " (" + category + ")",
                    "https://picsum.photos/seed/deal" + i + "/400/400",
                    "https://example.com/aff/MOCK-" + i,
                    category, original, current, "EUR");
        }).toList();
    }
}
