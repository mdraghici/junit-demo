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

    @Test
    void total_multipleItems_returnsSum() {
        // Arrange (pregatim datele si obiectele necesare)


        // Act (executam actiunea testata - un singur apel)


        // Assert (verificam rezultatul)
        fail("Not yet implemented");
    }

    @Test
    void total_emptyList_returnsZero() {
        // Arrange


        // Act


        // Assert
        fail("Not yet implemented");
    }

    @Test
    void withVat_appliesRomanianVat() {
        // Arrange


        // Act


        // Assert - la double-uri putem folosi un delta (toleranta)
        fail("Not yet implemented");
    }

    @Test
    void givenTotalOver200_whenCheckingShipping_thenItIsFree() {
        // Given - contextul initial

        // When - actiunea

        // Then - rezultatul asteptat
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("assertAll grupeaza mai multe verificari inrudite")
    void applyDiscount_multipleRelatedAssertions() {
        // Arrange
        calculator = new PriceCalculator();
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
        calculator = new PriceCalculator();
        assertNotNull(calculator);
        assertFalse(calculator.isFreeShippingEligible(199.99));
        assertIterableEquals(
            List.of(1, 2, 3),
            List.of(1, 2, 3),
            "Listele ar trebui sa aiba aceleasi elemente, in aceeasi ordine");
    }
}
