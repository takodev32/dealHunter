package fr.dealhunter.catalog.deal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class DealTest {

    @ParameterizedTest(name = "{0} → {1} = -{2}%")
    @CsvSource({
            "100.00, 60.00, 40",
            "100.00, 100.00, 0",
            "99.99, 66.66, 33",   // arrondi HALF_UP
            "0.00, 0.00, 0",      // prix d'origine nul : pas de division par zéro
            "50.00, 55.00, 0"   // hausse de prix : remise négative
    })
    void computesDiscount(BigDecimal original, BigDecimal deal, int expected) {
        assertThat(Deal.computeDiscount(original, deal)).isEqualTo(expected);
    }
}
