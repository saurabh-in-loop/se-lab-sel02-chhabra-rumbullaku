package de.haw.hamburg.sel.ex_ecommerce;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Map;

// Concrete Strategy: PayPal. These are the exercise's dummy accounts.
public class PayPalPayment implements PaymentStrategy {
    private final PrintStream out;
    public PayPalPayment() { this(System.out); }
    public PayPalPayment(PrintStream out) { this.out = out; }

    private static final Map<String, String> ACCOUNTS =
        Map.of("studi@haw.de", "Passw0rd", "prof@haw.de", "qwertz");

    @Override
    public boolean pay(int amount, BufferedReader reader) throws IOException {
        out.print("PayPal test email: ");
        String email = reader.readLine();
        out.print("PayPal test password: ");
        String password = reader.readLine();
        if (email == null || password == null || !password.equals(ACCOUNTS.get(email))) {
            return false;
        }
        out.println("Paying " + CatalogueMenu.euros(amount) + " using PayPal.");
        return true;
    }
}
