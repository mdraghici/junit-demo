package com.example.shop;

import com.example.shop.doubles.DummyEmailNotifier;
import com.example.shop.doubles.SpyEmailNotifier;
import com.example.shop.doubles.StubPaymentGateway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DEMONSTREAZA: test doubles SCRISE DE MANA (terminologia lui Gerard Meszaros):
 *
 *  DUMMY - doar umple un parametru; nu e folosit deloc
 *  STUB  - intoarce raspunsuri pre-configurate (alimenteaza SUT-ul cu date)
 *  FAKE  - implementare reala dar simplificata (ex: repo in-memory in loc de DB)
 *  SPY   - inregistreaza apelurile primite, pentru inspectie ulterioara
 *  MOCK  - obiect pe care ii VERIFICI interactiunile (vezi testele cu Mockito)
 *
 * Diferenta esentiala:
 *   stub/fake => verificare de STARE   (ce rezultat a produs SUT-ul?)
 *   mock/spy  => verificare de COMPORTAMENT (ce apeluri a facut SUT-ul?)
 */
@DisplayName("Test doubles scrise de mana: dummy, stub, fake, spy")
class TestDoublesHandwrittenTest {

    private Order sampleOrder() {
        Order order = new Order("ORD-100", "ana@example.com");
        order.addLine("Laptop", 1, 3000.0);
        return order;
    }

    @Test
    @DisplayName("STUB + FAKE: plata reusita => comanda PAID si salvata")
    void placeOrder_paymentSucceeds_orderPaidAndSaved() {
        // Arrange
        //  - STUB: gateway-ul raspunde mereu cu succes
        //  - FAKE: repository in-memory, cu comportament real dar simplificat
        //  - SPY:  notifier care doar inregistreaza emailurile
        StubPaymentGateway stubGateway = StubPaymentGateway.alwaysSucceeds("TX-1");
        InMemoryOrderRepository fakeRepo = new InMemoryOrderRepository();
        SpyEmailNotifier spyNotifier = new SpyEmailNotifier();

        OrderService service = new OrderService(
                stubGateway, fakeRepo, spyNotifier, new DiscountPolicy());
        Order order = sampleOrder();

        // Act
        double paid = service.placeOrder(order);

        // Assert - verificare de STARE prin fake
        assertEquals(Order.Status.PAID, order.getStatus());
        assertEquals(2550.0, paid, 0.001); // 3000 * 0.85 (discount 15%)
        assertTrue(fakeRepo.findById("ORD-100").isPresent(),
                "Comanda trebuie sa fie persistata in fake repo");

        // Assert - verificare de COMPORTAMENT prin spy
        assertEquals(1, spyNotifier.getSentEmails().size());
        SpyEmailNotifier.SentEmail email = spyNotifier.getSentEmails().get(0);
        assertEquals("ana@example.com", email.to());
        assertEquals(2550.0, email.amount(), 0.001);
    }

    @Test
    @DisplayName("STUB (esec) + DUMMY: plata esuata => exceptie, fara email")
    void placeOrder_paymentFails_throwsAndNoEmailSent() {
        // Arrange
        //  - STUB configurat sa esueze
        //  - DUMMY: notifier-ul nu trebuie atins deloc in acest scenariu
        StubPaymentGateway stubGateway = StubPaymentGateway.alwaysFails("card expirat");
        InMemoryOrderRepository fakeRepo = new InMemoryOrderRepository();

        OrderService service = new OrderService(
                stubGateway, fakeRepo, new DummyEmailNotifier(), new DiscountPolicy());
        Order order = sampleOrder();

        // Act + Assert
        OrderService.PaymentFailedException ex = assertThrows(
                OrderService.PaymentFailedException.class,
                () -> service.placeOrder(order));

        assertTrue(ex.getMessage().contains("card expirat"));
        assertEquals(Order.Status.CANCELLED, order.getStatus());
        // Dummy-ul arunca AssertionError daca ar fi apelat => testul ar pica singur
    }
}
