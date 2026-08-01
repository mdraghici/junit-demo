package com.example.shop;

import com.example.shop.doubles.StubPaymentGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TEST SOCIAL (SOCIABLE): SUT-ul lucreaza cu colaboratorii REALI.
 * Inlocuim DOAR granitele pe care nu le putem controla (gateway-ul extern de plati).
 *
 *  - DiscountPolicy: obiect REAL (logica pura, rapida, determinista)
 *  - InMemoryOrderRepository: implementare REALA in-memory (fake la granita cu DB-ul)
 *  - PaymentGateway: stub - singura dependinta cu adevarat externa
 *
 *  + testeaza integrarea reala dintre unitati; rezista la refactorizare
 *  + verificare de STARE, nu de interactiuni => teste mai putin fragile
 *  - un esec poate proveni din oricare colaborator (localizare mai grea)
 *
 * COMPARA cu OrderServiceIsolatedTest: aceleasi scenarii, filozofii diferite.
 * (Izolat = scoala "mockist"/londoneza; social = scoala "clasica"/Detroit.)
 */
@DisplayName("OrderService - test SOCIAL (colaboratori reali)")
class OrderServiceSocialTest {

    private InMemoryOrderRepository repository;
    private RecordingNotifier notifier;

    @BeforeEach
    void setUp() {
        repository = new InMemoryOrderRepository();
        notifier = new RecordingNotifier();
    }

    private OrderService serviceWith(PaymentGateway gateway) {
        // DiscountPolicy REAL - nu-i dictam rezultatul, il calculeaza singur
        return new OrderService(gateway, repository, notifier, new DiscountPolicy());
    }

    @Test
    @DisplayName("discountul REAL de 15% se aplica pentru comenzi de peste 1000 lei")
    void placeOrder_bigOrder_realDiscountApplied() {
        // Arrange
        OrderService service = serviceWith(StubPaymentGateway.alwaysSucceeds("TX-1"));
        Order order = new Order("ORD-7", "maria@example.com");
        order.addLine("Monitor", 2, 700.0); // total brut: 1400

        // Act
        double paid = service.placeOrder(order);

        // Assert - DiscountPolicy real a calculat: 1400 * 0.85 = 1190
        assertEquals(1190.0, paid, 0.001);
        assertEquals(Order.Status.PAID, order.getStatus());

        // Repository-ul real (in-memory) chiar a persistat comanda
        assertTrue(repository.findById("ORD-7").isPresent());
        assertEquals(1, repository.count());

        // Emailul a plecat cu suma finala corecta
        assertEquals(1, notifier.count);
        assertEquals(1190.0, notifier.lastAmount, 0.001);
    }

    @Test
    @DisplayName("sub pragul de discount, se plateste totalul intreg")
    void placeOrder_smallOrder_noDiscount() {
        // Arrange
        OrderService service = serviceWith(StubPaymentGateway.alwaysSucceeds("TX-2"));
        Order order = new Order("ORD-8", "dan@example.com");
        order.addLine("Mouse", 1, 120.0);

        // Act
        double paid = service.placeOrder(order);

        // Assert
        assertEquals(120.0, paid, 0.001);
    }

    @Test
    @DisplayName("plata esuata: comanda CANCELLED ajunge totusi in repository")
    void placeOrder_paymentFails_cancelledOrderIsPersisted() {
        // Arrange
        OrderService service = serviceWith(StubPaymentGateway.alwaysFails("card blocat"));
        Order order = new Order("ORD-9", "vlad@example.com");
        order.addLine("SSD", 1, 400.0);

        // Act + Assert
        assertThrows(OrderService.PaymentFailedException.class,
                () -> service.placeOrder(order));

        // Verificare de STARE prin colaboratorul real:
        Order saved = repository.findById("ORD-9").orElseThrow();
        assertEquals(Order.Status.CANCELLED, saved.getStatus());
        assertEquals(0, notifier.count, "Niciun email la plata esuata");
    }

    /** Mic spy local - suficient pentru verificarea de stare. */
    private static class RecordingNotifier implements EmailNotifier {
        int count;
        double lastAmount;

        @Override
        public void sendOrderConfirmation(String toEmail, String orderId, double amount) {
            count++;
            lastAmount = amount;
        }
    }
}
