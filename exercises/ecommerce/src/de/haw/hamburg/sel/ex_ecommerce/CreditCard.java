package de.haw.hamburg.sel.ex_ecommerce;

/** Exercise-only card with a simulated EUR 1,000 limit. No card details are kept. */
public class CreditCard {
    private int amount = 100_000;
    CreditCard(String number, String date, String cvv) { }
    public void setAmount(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Insufficient funds");
        this.amount = amount;
    }
    public int getAmount() { return amount; }
}
