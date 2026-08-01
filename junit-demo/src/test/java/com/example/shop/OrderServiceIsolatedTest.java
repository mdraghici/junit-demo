package com.example.shop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * TEST IZOLAT (SOLITARY): TOATE colaboratorii SUT-ului sunt inlocuiti
 * cu test doubles generate de Mockito.
 *
 *  + esec = sigur in OrderService (localizare precisa a bug-ului)
 *  + rapid, fara I/O, fara servicii externe
 *  - cuplat la implementare: refactorizarea interactiunilor sparge testele
 *
 * Mockito in 3 pasi:
 *  1. mock-uri:      @Mock / mock(Clasa.class)
 *  2. stubbing:      when(mock.metoda(...)).thenReturn(...)   [rol de STUB]
 *  3. verificare:    verify(mock).metoda(...)                 [rol de MOCK]
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService - test IZOLAT (toate dependintele sunt mock-uri Mockito)")
class OrderServiceIsolatedTest {

    @Mock private PaymentGateway paymentGateway;
    @Mock private OrderRepository repository;
    @Mock private EmailNotifier emailNotifier;
    @Mock private DiscountPolicy discountPolicy; // chiar si logica pura e mock-uita aici

    @Captor private ArgumentCaptor<Order> orderCaptor;

    private OrderService service;
    private Order order;

    @BeforeEach
    void setUp() {
        service = new OrderService(paymentGateway, repository, emailNotifier, discountPolicy);
        order = new Order("ORD-42", "ion@example.com");
        order.addLine("Tastatura", 2, 300.0); // total brut: 600
    }

    @Test
    @DisplayName("happy path: stub-uim plata cu succes si verificam toate interactiunile")
    void placeOrder_success_verifiesAllInteractions() {
        // Arrange - STUBBING: dictam ce raspund dependintele
        when(discountPolicy.discountedTotal(600.0)).thenReturn(540.0);
        when(paymentGateway.charge("ion@example.com", 540.0))
                .thenReturn(PaymentGateway.PaymentResult.ok("TX-99"));

        // Act
        double paid = service.placeOrder(order);

        // Assert - stare
        assertEquals(540.0, paid, 0.001);
        assertEquals(Order.Status.PAID, order.getStatus());

        // Assert - COMPORTAMENT: verificam ca SUT-ul a interactionat corect
        verify(discountPolicy).discountedTotal(600.0);
        verify(paymentGateway, times(1)).charge("ion@example.com", 540.0);
        verify(emailNotifier).sendOrderConfirmation("ion@example.com", "ORD-42", 540.0);

        // ArgumentCaptor: capturam obiectul trimis catre repository si il inspectam
        verify(repository).save(orderCaptor.capture());
        Order savedOrder = orderCaptor.getValue();
        assertEquals("ORD-42", savedOrder.getId());
        assertEquals(Order.Status.PAID, savedOrder.getStatus());

        // Nimic altceva nu s-a intamplat pe aceste mock-uri
        verifyNoMoreInteractions(paymentGateway, emailNotifier, repository);
    }

    @Test
    @DisplayName("plata esuata: comanda CANCELLED, emailul NU se trimite")
    void placeOrder_paymentFails_cancelsAndSendsNoEmail() {
        // Arrange - matcher-e flexibile: anyDouble(), anyString()
        when(discountPolicy.discountedTotal(anyDouble())).thenReturn(540.0);
        when(paymentGateway.charge(anyString(), anyDouble()))
                .thenReturn(PaymentGateway.PaymentResult.failed("fonduri insuficiente"));

        // Act + Assert
        assertThrows(OrderService.PaymentFailedException.class,
                () -> service.placeOrder(order));

        assertEquals(Order.Status.CANCELLED, order.getStatus());
        verify(repository).save(order);
        // verificam ABSENTA unei interactiuni:
        verify(emailNotifier, never()).sendOrderConfirmation(any(), any(), anyDouble());
        verifyNoInteractions(emailNotifier);
    }

    @Test
    @DisplayName("comanda goala: validarea pica INAINTE de orice colaborator")
    void placeOrder_emptyOrder_noCollaboratorTouched() {
        // Arrange
        Order emptyOrder = new Order("ORD-0", "gol@example.com");

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.placeOrder(emptyOrder));

        // Niciun colaborator nu trebuie atins - validarea e prima
        verifyNoInteractions(discountPolicy, paymentGateway, repository, emailNotifier);
    }

    @Test
    @DisplayName("thenThrow: simulam o exceptie venita din dependinta externa")
    void placeOrder_gatewayThrows_exceptionPropagates() {
        // Arrange - stub care ARUNCA, simuland de ex. un timeout de retea
        when(discountPolicy.discountedTotal(anyDouble())).thenReturn(540.0);
        when(paymentGateway.charge(anyString(), anyDouble()))
                .thenThrow(new RuntimeException("Timeout la procesatorul de plati"));

        // Act + Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.placeOrder(order));
        assertEquals("Timeout la procesatorul de plati", ex.getMessage());
    }
}
