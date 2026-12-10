package de.haw.hamburg.sel.ex_ecommerce;


import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;

// Concrete Strategy: PayPal. These are the exercise's dummy accounts.
public class PayPalPayment implements PaymentStrategy {
    private static final Map<String, String> ACCOUNTS =
        Map.of("studi@haw.de", "Passw0rd", "prof@haw.de", "qwertz");

    @Override
    public boolean pay(int amount, BufferedReader reader) throws IOException {
        System.out.print("PayPal test email: ");
        String email = reader.readLine();
        System.out.print("PayPal test password: ");
        String password = reader.readLine();
        if (email == null || password == null || !password.equals(ACCOUNTS.get(email))) {
            return false;
        }
        System.out.println("Paying " + amount + " using PayPal.");
        return true;
    }
}
