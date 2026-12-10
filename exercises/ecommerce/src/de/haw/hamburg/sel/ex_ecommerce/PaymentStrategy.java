package de.haw.hamburg.sel.ex_ecommerce;


import java.io.BufferedReader;
import java.io.IOException;

// Strategy interface: how an order is paid.
public interface PaymentStrategy {
    boolean pay(int amount, BufferedReader reader) throws IOException;
}
