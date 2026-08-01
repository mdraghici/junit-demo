package com.example.shop;

import java.util.ArrayList;
import java.util.List;

/** Model simplu de comanda. */
public class Order {

    public enum Status { NEW, PAID, SHIPPED, CANCELLED }

    private final String id;
    private final String customerEmail;
    private final List<OrderLine> lines = new ArrayList<>();
    private Status status = Status.NEW;

    public Order(String id, String customerEmail) {
        this.id = id;
        this.customerEmail = customerEmail;
    }

    public void addLine(String product, int quantity, double unitPrice) {
        lines.add(new OrderLine(product, quantity, unitPrice));
    }

    public double total() {
        return lines.stream()
                .mapToDouble(l -> l.quantity() * l.unitPrice())
                .sum();
    }

    public String getId() { return id; }
    public String getCustomerEmail() { return customerEmail; }
    public List<OrderLine> getLines() { return List.copyOf(lines); }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public record OrderLine(String product, int quantity, double unitPrice) { }
}
