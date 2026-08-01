package com.example.shop.doubles;

import com.example.shop.EmailNotifier;

import java.util.ArrayList;
import java.util.List;

/**
 * SPY scris de mana: INREGISTREAZA apelurile primite, ca sa le putem
 * inspecta in Assert. (Mockito face acelasi lucru automat cu verify().)
 */
public class SpyEmailNotifier implements EmailNotifier {

    public record SentEmail(String to, String orderId, double amount) { }

    private final List<SentEmail> sentEmails = new ArrayList<>();

    @Override
    public void sendOrderConfirmation(String toEmail, String orderId, double amount) {
        sentEmails.add(new SentEmail(toEmail, orderId, amount));
    }

    public List<SentEmail> getSentEmails() {
        return List.copyOf(sentEmails);
    }
}
