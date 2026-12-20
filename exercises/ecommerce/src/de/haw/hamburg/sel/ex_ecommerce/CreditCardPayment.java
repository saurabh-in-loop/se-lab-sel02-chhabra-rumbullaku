package de.haw.hamburg.sel.ex_ecommerce;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;

// Concrete Strategy: simulated credit-card payment (no real card processing).
public class CreditCardPayment implements PaymentStrategy {
    private final PrintStream out;
    public CreditCardPayment() { this(System.out); }
    public CreditCardPayment(PrintStream out) { this.out = out; }

    @Override
    public boolean pay(int amount, BufferedReader reader) throws IOException {
        out.print("Dummy card number (16 digits): ");
        String number = reader.readLine();
        out.print("Dummy expiry (MM/YY): ");
        String expiry = reader.readLine();
        out.print("Dummy CVV (3 digits): ");
        String cvv = reader.readLine();
        if (number == null || expiry == null || cvv == null
                || !number.matches("[0-9]{16}")
                || !expiry.matches("(0[1-9]|1[0-2])/[0-9]{2}")
                || !cvv.matches("[0-9]{3}")) return false;

        CreditCard card = new CreditCard(number, expiry, cvv);
        if (amount > card.getAmount()) return false;
        card.setAmount(card.getAmount() - amount);
        out.println("Paying " + CatalogueMenu.euros(amount) + " using credit card.");
        return true;
    }
}
