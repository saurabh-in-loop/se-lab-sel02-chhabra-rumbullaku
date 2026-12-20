package de.haw.hamburg.sel.ex_ecommerce;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Objects;

/**
 * Strategy context. Order owns the total in cents and delegates the algorithm
 * to PaymentStrategy. PayPalPayment and CreditCardPayment are concrete strategies.
 */
public class Order {
    private int totalCost;
    private boolean closed;
    private PaymentStrategy paymentStrategy;

    public void add(ProductData product, int quantity) {
        if (closed) throw new IllegalStateException("Order is closed");
        if (quantity <= 0) throw new IllegalArgumentException("Invalid quantity");
        int lineCost = Math.multiplyExact(product.cents(), quantity);
        totalCost = Math.addExact(totalCost, lineCost);
    }
    public int getTotalCost() { return totalCost; }
    public boolean isClosed() { return closed; }

    public void setPaymentStrategy(PaymentStrategy strategy) {
        paymentStrategy = Objects.requireNonNull(strategy);
    }

    public boolean pay(BufferedReader reader) throws IOException {
        if (closed || totalCost <= 0 || paymentStrategy == null) return false;
        closed = paymentStrategy.pay(totalCost, reader);
        return closed;
    }
}
