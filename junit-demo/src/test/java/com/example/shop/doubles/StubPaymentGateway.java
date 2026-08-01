package com.example.shop.doubles;

import com.example.shop.PaymentGateway;

/**
 * STUB scris de mana: intoarce raspunsuri PRE-CONFIGURATE.
 * Rolul lui: sa alimenteze SUT-ul cu date de intrare indirecte.
 * Nu verificam nimic PE stub - verificam starea/rezultatul SUT-ului.
 */
public class StubPaymentGateway implements PaymentGateway {

    private final PaymentResult cannedResult;

    private StubPaymentGateway(PaymentResult result) {
        this.cannedResult = result;
    }

    public static StubPaymentGateway alwaysSucceeds(String txId) {
        return new StubPaymentGateway(PaymentResult.ok(txId));
    }

    public static StubPaymentGateway alwaysFails(String error) {
        return new StubPaymentGateway(PaymentResult.failed(error));
    }

    @Override
    public PaymentResult charge(String customerEmail, double amount) {
        return cannedResult;
    }
}
