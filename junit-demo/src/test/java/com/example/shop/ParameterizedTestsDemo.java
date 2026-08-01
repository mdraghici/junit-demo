package com.example.shop;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DEMONSTREAZA: @ParameterizedTest - acelasi test rulat cu date diferite.
 * Elimina copy-paste-ul de teste aproape identice.
 *
 * Surse de date:
 *  - @ValueSource     : un singur parametru, valori simple
 *  - @CsvSource       : mai multi parametri, inline
 *  - @CsvFileSource   : mai multi parametri, dintr-un fisier CSV din resources
 *  - @MethodSource    : date complexe / obiecte, generate de o metoda statica
 *  - @EnumSource      : ruleaza testul pentru fiecare valoare a unui enum
 */
@DisplayName("Parametrized testing - toate sursele de date")
class ParameterizedTestsDemo {

    private final PriceCalculator calculator = new PriceCalculator();

    // ---------- @ValueSource: un parametru, valori primitive ----------

    @ParameterizedTest(name = "total={0} => livrare gratuita")
    @ValueSource(doubles = { 200.0, 250.5, 1000.0 })
    void isFreeShippingEligible_totalsOverThreshold_returnTrue(double total) {
        assertTrue(calculator.isFreeShippingEligible(total));
    }

    @ParameterizedTest(name = "total={0} => livrare cu plata")
    @ValueSource(doubles = { 0.0, 50.0, 199.99 })
    void isFreeShippingEligible_totalsUnderThreshold_returnFalse(double total) {
        assertFalse(calculator.isFreeShippingEligible(total));
    }

    // ---------- @CsvSource: mai multi parametri, inline ----------

    @ParameterizedTest(name = "{0} lei cu {1}% discount => {2} lei")
    @CsvSource({
        "100.0,  0,   100.0",
        "100.0, 10,    90.0",
        "100.0, 50,    50.0",
        "100.0, 100,    0.0",
        "250.0, 20,   200.0"
    })
    void applyDiscount_variousInputs_expectedResults(
            double price, double percent, double expected) {
        assertEquals(expected, calculator.applyDiscount(price, percent), 0.001);
    }

    @ParameterizedTest(name = "discount invalid: {0}%")
    @CsvSource({ "-1", "-100", "101", "999" })
    void applyDiscount_invalidPercent_throws(double percent) {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.applyDiscount(100, percent));
    }

    // ---------- @CsvFileSource: datele stau intr-un fisier separat ----------

    @ParameterizedTest(name = "[din CSV] {0} net => {1} brut")
    @CsvFileSource(resources = "/vat-cases.csv", numLinesToSkip = 1)
    void withVat_casesFromCsvFile(double net, double expectedGross) {
        assertEquals(expectedGross, calculator.withVat(net), 0.01);
    }

    // ---------- @MethodSource: date complexe (obiecte intregi) ----------

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("discountScenarios")
    void discountPolicy_scenarios(String description, double total, double expected) {
        DiscountPolicy policy = new DiscountPolicy();
        assertEquals(expected, policy.discountedTotal(total), 0.001,
                description);
    }

    /** Metoda-sursa: statica, fara parametri, intoarce Stream<Arguments>. */
    static Stream<Arguments> discountScenarios() {
        return Stream.of(
            Arguments.of("sub prag - fara discount",      499.99, 499.99),
            Arguments.of("exact 500 - 10% discount",      500.0,  450.0),
            Arguments.of("intre praguri - 10% discount",  800.0,  720.0),
            Arguments.of("exact 1000 - 15% discount",    1000.0,  850.0),
            Arguments.of("peste 1000 - 15% discount",    2000.0, 1700.0)
        );
    }

    // ---------- @EnumSource: ruleaza pentru fiecare valoare din enum ----------

    @ParameterizedTest(name = "status {0} poate fi setat pe comanda")
    @EnumSource(Order.Status.class)
    void order_acceptsAllStatuses(Order.Status status) {
        Order order = new Order("ORD-1", "client@example.com");
        order.setStatus(status);
        assertEquals(status, order.getStatus());
    }

    @ParameterizedTest(name = "status final: {0}")
    @EnumSource(value = Order.Status.class, names = { "SHIPPED", "CANCELLED" })
    void enumSource_canFilterSpecificValues(Order.Status finalStatus) {
        // names = filtreaza doar anumite valori din enum
        assertNotEquals(Order.Status.NEW, finalStatus);
    }
}
