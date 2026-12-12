package fr.dealhunter.ingestion.provider;

import java.util.List;

/**
 * Port (architecture hexagonale) : une source de promotions.
 * Une implémentation par partenaire d'affiliation (AliExpress Portals, Amazon Partenaires, Awin…).
 * Utiliser les API officielles des programmes d'affiliation, pas de scraping.
 */
public interface DealProvider {

    /** Identifiant court de la source, ex. "aliexpress". */
    String source();

    List<RawProduct> fetchProducts();
}
