package com.example.shop;

/**
 * Serviciul testat (SUT = System Under Test) in testele cu mocks/stubs/fakes.
 * Orchestreaza: discount -> plata -> persistenta -> notificare.
 */
public class OrderService {

    private final PaymentGateway paymentGateway;
    private final OrderRepository repository;
    private final EmailNotifier emailNotifier;
    private final DiscountPolicy discountPolicy;

    public OrderService(PaymentGateway paymentGateway,
                        OrderRepository repository,
                        EmailNotifier emailNotifier,
                        DiscountPolicy discountPolicy) {
        this.paymentGateway = paymentGateway;
        this.repository = repository;
        this.emailNotifier = emailNotifier;
        this.discountPolicy = discountPolicy;
    }

    /**
     * Plaseaza comanda: calculeaza totalul cu discount, incearca plata,
     * salveaza si trimite confirmarea. Intoarce suma efectiv platita.
     */
    public double placeOrder(Order order) {
        if (order.getLines().isEmpty()) {
            throw new IllegalArgumentException("Comanda nu are produse");
        }

        double amountToPay = discountPolicy.discountedTotal(order.total());

        PaymentGateway.PaymentResult result =
                paymentGateway.charge(order.getCustomerEmail(), amountToPay);

        if (!result.success()) {
            order.setStatus(Order.Status.CANCELLED);
            repository.save(order);
            throw new PaymentFailedException("Plata a esuat: " + result.error());
        }

        order.setStatus(Order.Status.PAID);
        repository.save(order);
        emailNotifier.sendOrderConfirmation(
                order.getCustomerEmail(), order.getId(), amountToPay);

        return amountToPay;
    }

    public static class PaymentFailedException extends RuntimeException {
        public PaymentFailedException(String message) {
            super(message);
        }
    }
}
