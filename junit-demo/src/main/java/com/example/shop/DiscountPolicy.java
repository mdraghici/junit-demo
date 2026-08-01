package com.example.shop;

/**
 * Colaborator REAL, cu logica pura. In testele "sociale" il folosim direct,
 * fara sa-l inlocuim cu un test double.
 */
public class DiscountPolicy {

    /** Peste 500 lei => 10% discount; peste 1000 lei => 15%. */
    public double discountedTotal(double total) {
        if (total >= 1000) return total * 0.85;
        if (total >= 500)  return total * 0.90;
        return total;
    }
}
