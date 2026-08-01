package com.example.shop;

/** Dependinta cu side-effect (trimite email). Ideala pentru a demonstra un MOCK:
 *  nu ne intereseaza ce intoarce, ci DACA si CUM a fost apelata (verify). */
public interface EmailNotifier {
    void sendOrderConfirmation(String toEmail, String orderId, double amount);
}
