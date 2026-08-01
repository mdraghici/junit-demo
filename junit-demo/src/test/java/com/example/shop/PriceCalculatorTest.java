package com.example.shop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DEMONSTREAZA:
 *  1. Template-ul AAA (Arrange - Act - Assert)
 *  2. Echivalentul BDD: Given - When - Then
 *  3. Asserts simple din JUnit 5
 *
 * Regula de aur: UN test = UN comportament verificat.
 * Numele testului descrie comportamentul: metoda_scenariu_rezultatAsteptat.
 */
@DisplayName("PriceCalculator - teste de baza (AAA)")
class PriceCalculatorTest {

    private PriceCalculator calculator;

    @BeforeEach
    void setUp() {
        // Arrange comun tuturor testelor: un SUT proaspat pentru fiecare test
        calculator = new PriceCalculator();
    }

    @Test
    @DisplayName("total() aduna corect preturile")
    void total_multipleItems_returnsSum() {
        // Arrange (pregatim datele si obiectele necesare)
        List<Double> prices = List.of(10.0, 20.0, 30.0);

        // Act (executam EXACT actiunea testata - un singur apel)
        double result = calculator.total(prices);

        // Assert (verificam rezultatul)
        assertEquals(60.0, result);
    }

    @Test
    @DisplayName("total() pe lista goala intoarce 0")
    void total_emptyList_returnsZero() {
        // Arrange
        List<Double> prices = List.of();

        // Act
        double result = calculator.total(prices);

        // Assert
        assertEquals(0.0, result);
    }

    @Test
    @DisplayName("withVat() - assertEquals cu delta pentru double-uri")
    void withVat_appliesRomanianVat() {
        // Arrange
        double netPrice = 100.0;

        // Act
        double gross = calculator.withVat(netPrice);

        // Assert - la double-uri folosim intotdeauna un delta (toleranta)
        assertEquals(119.0, gross, 0.001);
    }

    @Test
    @DisplayName("Acelasi test scris in stil Given-When-Then (BDD)")
    void givenTotalOver200_whenCheckingShipping_thenItIsFree() {
        // Given - contextul initial
        double cartTotal = 250.0;

        // When - actiunea
        boolean eligible = calculator.isFreeShippingEligible(cartTotal);

        // Then - rezultatul asteptat
        assertTrue(eligible, "Peste 200 lei livrarea ar trebui sa fie gratuita");
    }

    @Test
    @DisplayName("assertAll grupeaza mai multe verificari inrudite")
    void applyDiscount_multipleRelatedAssertions() {
        // Arrange
        double price = 200.0;

        // Act
        double half = calculator.applyDiscount(price, 50);
        double none = calculator.applyDiscount(price, 0);
        double full = calculator.applyDiscount(price, 100);

        // Assert - assertAll ruleaza TOATE verificarile si raporteaza toate esecurile,
        // spre deosebire de asserts succesive care se opresc la primul esec
        assertAll("discount",
            () -> assertEquals(100.0, half),
            () -> assertEquals(200.0, none),
            () -> assertEquals(0.0, full)
        );
    }

    @Test
    @DisplayName("Alte asserts utile: assertNotNull, assertFalse, assertIterableEquals")
    void otherCommonAsserts() {
        assertNotNull(calculator);
        assertFalse(calculator.isFreeShippingEligible(199.99));
        assertIterableEquals(
            List.of(1, 2, 3),
            List.of(1, 2, 3),
            "Listele ar trebui sa aiba aceleasi elemente, in aceeasi ordine");
    }
}
