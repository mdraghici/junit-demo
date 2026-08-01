package com.example.shop;

/**
 * Dependinta externa (ex: Stripe/PayPal). In teste izolate NU vrem
 * sa apelam serviciul real => o inlocuim cu stub/mock.
 */
public interface PaymentGateway {

    /** Incearca plata; intoarce un id de tranzactie daca reuseste. */
    PaymentResult charge(String customerEmail, double amount);

    record PaymentResult(boolean success, String transactionId, String error) {
        public static PaymentResult ok(String txId) {
            return new PaymentResult(true, txId, null);
        }
        public static PaymentResult failed(String error) {
            return new PaymentResult(false, null, error);
        }
    }
}
