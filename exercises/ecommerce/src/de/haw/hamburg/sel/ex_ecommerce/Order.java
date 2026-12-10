package de.haw.hamburg.sel.ex_ecommerce;


import java.io.BufferedReader;
import java.io.IOException;
import java.util.Objects;

// Context: delegates payment to the selected PaymentStrategy.
public class Order {
    private int totalCost;
    private boolean closed;
    private PaymentStrategy paymentStrategy;

    public void setTotalCost(int cost) {
        if (closed || cost < 0) throw new IllegalArgumentException("Invalid order cost");
        totalCost = Math.addExact(totalCost, cost);
    }
    public int getTotalCost() { return totalCost; }
    public boolean isClosed() { return closed; }
    public void setClosed() { closed = true; }

    public void setPaymentStrategy(PaymentStrategy strategy) {
        paymentStrategy = Objects.requireNonNull(strategy);
    }

    public boolean pay(BufferedReader reader) throws IOException {
        if (closed || totalCost <= 0 || paymentStrategy == null) return false;
        return paymentStrategy.pay(totalCost, reader);
    }
}
