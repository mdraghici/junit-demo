package com.example.shop.doubles;

import com.example.shop.EmailNotifier;

/**
 * DUMMY: exista doar ca sa satisfaca semnatura constructorului.
 * Nu e folosit efectiv in scenariul testat (ex: cand plata esueaza,
 * emailul nu se trimite niciodata).
 */
public class DummyEmailNotifier implements EmailNotifier {
    @Override
    public void sendOrderConfirmation(String toEmail, String orderId, double amount) {
        throw new AssertionError("Dummy-ul nu ar trebui apelat niciodata in acest test!");
    }
}
