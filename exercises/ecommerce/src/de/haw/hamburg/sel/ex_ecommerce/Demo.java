package de.haw.hamburg.sel.ex_ecommerce;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Map;

public class Demo {
    private static final Map<Integer, Integer> PRICES =
        Map.of(1, 2200, 2, 1850, 3, 1100, 4, 890);

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        Order order = new Order();

        while (!order.isClosed()) {
            String continueChoice;
            do {
                System.out.println("1 - Mother board\n2 - CPU\n3 - HDD\n4 - Memory");
                int choice = readInt(reader, "Select a product: ");
                if (choice == -1) return;
                if (!PRICES.containsKey(choice)) {
                    System.out.println("Unknown product.");
                    continueChoice = "Y";
                    continue;
                }
                int count = readInt(reader, "Count: ");
                if (count == -1) return;
                if (count <= 0) {
                    System.out.println("Count must be positive.");
                    continueChoice = "Y";
                    continue;
                }
                order.setTotalCost(Math.multiplyExact(PRICES.get(choice), count));
                System.out.print("Continue selecting products? Y/N: ");
                continueChoice = reader.readLine();
                if (continueChoice == null) return;
            } while (continueChoice.equalsIgnoreCase("Y"));

            System.out.print("Pay " + order.getTotalCost() + " units or Continue shopping? P/C: ");
            String proceed = reader.readLine();
            if (proceed == null) return;
            if (!proceed.equalsIgnoreCase("P")) continue;

            // The context does not know which concrete algorithm is used.
            for (;;) {
                System.out.println("1 - PayPal\n2 - Credit card");
                int method = readInt(reader, "Payment method: ");
                if (method == -1) return;
                if (method == 1) order.setPaymentStrategy(new PayPalPayment());
                else if (method == 2) order.setPaymentStrategy(new CreditCardPayment());
                else { System.out.println("Unknown payment method."); continue; }
                if (order.pay(reader)) {
                    System.out.println("Payment has been successful.");
                    order.setClosed();
                    break;
                }
                System.out.println("FAIL! Please, check your data.");
                System.out.print("Retry? Y/N: ");
                String retry = reader.readLine();
                if (retry == null || !retry.equalsIgnoreCase("Y")) return;
            }
        }
        System.out.println("Thank you. Goodbye!");
    }

    private static int readInt(BufferedReader reader, String prompt) throws IOException {
        for (;;) {
            System.out.print(prompt);
            String line = reader.readLine();
            if (line == null) return -1;
            try {
                int value = Integer.parseInt(line.trim());
                if (value >= 0) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a nonnegative number.");
        }
    }
}
