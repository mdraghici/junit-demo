package com.example.shop;

import java.util.List;

/**
 * Clasa simpla, pura (fara dependinte) — perfecta pentru teste de baza:
 * AAA, asserts simple, parametrized testing.
 */
public class PriceCalculator {

    /** Suma preturilor. Lista goala => 0. */
    public double total(List<Double> prices) {
        return prices.stream().mapToDouble(Double::doubleValue).sum();
    }

    /** Aplica un discount procentual (0-100). */
    public double applyDiscount(double price, double percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Discount invalid: " + percent);
        }
        return price - (price * percent / 100.0);
    }

    /** TVA 19% (Romania). */
    public double withVat(double netPrice) {
        return netPrice * 1.19;
    }

    /** Rotunjire la 2 zecimale. */
    public double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public boolean isFreeShippingEligible(double total) {
        return total >= 200.0;
    }
}
