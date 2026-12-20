package de.haw.hamburg.sel.ex_ecommerce;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.*;

/** Console client. It obtains views and product listings from the actual catalogue. */
public final class CatalogueMenu {
    record View(String path, CatalogueComponent node) {}

    private final List<View> views;
    private final BufferedReader in;
    private final PrintStream out;

    public CatalogueMenu(ProductGroup root, BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
        List<View> choices = new ArrayList<>();
        root.forEachGroup("", (path, group) -> choices.add(new View(path, group)));
        views = List.copyOf(choices);
        Set<Integer> ids = new HashSet<>();
        root.forEachProduct(product -> {
            if (!ids.add(product.number()))
                throw new IllegalArgumentException("Duplicate product number " + product.number());
        });
    }

    static String euros(int cents) {
        return String.format(Locale.ROOT, "%d.%02d EUR", cents / 100, cents % 100);
    }

    private Integer number(String prompt) throws IOException {
        while (true) {
            out.print(prompt);
            String line = in.readLine();
            if (line == null) return null;
            try {
                int n = Integer.parseInt(line.trim());
                if (n >= 0) return n;
            } catch (NumberFormatException ignored) {
                // Invalid input leaves the order unchanged.
            }
            out.println("Enter a nonnegative whole number.");
        }
    }

    private Map<Integer, ProductData> list(View view) {
        out.println(view.path());
        Map<Integer, ProductData> displayed = new LinkedHashMap<>();
        // Same call for the root and every subgroup. ProductGroup handles recursion.
        for (ProductData product : view.node().products()) {
            displayed.put(product.number(), product);
            out.printf("%2d  %s  %s%n", product.number(), product.name(), euros(product.cents()));
        }
        return displayed;
    }

    public Order select() throws IOException {
        Order order = new Order();
        int checkout = views.size();
        int cancel = checkout + 1;
        while (true) {
            out.println("0  All products");
            for (int i = 1; i < views.size(); i++)
                out.println(i + "  " + views.get(i).path());
            out.println(checkout + "  Checkout     " + cancel + "  Cancel");
            Integer choice = number("View: ");
            if (choice == null || choice == cancel) return null;
            if (choice == checkout) {
                if (order.getTotalCost() > 0) return order;
                out.println("Choose a product first.");
                continue;
            }
            if (choice >= views.size()) {
                out.println("Unknown view.");
                continue;
            }
            Map<Integer, ProductData> displayed = list(views.get(choice));
            if (displayed.isEmpty()) {
                out.println("No products in this group.");
                continue;
            }
            Integer id;
            while (true) {
                id = number("Product number (0 for groups): ");
                if (id == null) return null;
                if (id == 0 || displayed.containsKey(id)) break;
                out.println("Choose a number from this listing.");
            }
            if (id == 0) continue;
            Integer count = number("Quantity: ");
            if (count == null) return null;
            if (count == 0) {
                out.println("Quantity must be positive.");
                continue;
            }
            try {
                order.add(displayed.get(id), count);
                out.println("Order total " + euros(order.getTotalCost()));
            } catch (ArithmeticException tooLarge) {
                out.println("Quantity too large. Order unchanged.");
            }
        }
    }

    public boolean pay(Order order) throws IOException {
        if (order == null || order.isClosed() || order.getTotalCost() == 0) return false;
        while (true) {
            out.println("Pay " + euros(order.getTotalCost()));
            Integer method = number("1 PayPal, 2 credit card, 0 cancel: ");
            if (method == null || method == 0) return false;
            if (method == 1) order.setPaymentStrategy(new PayPalPayment(out));
            else if (method == 2) order.setPaymentStrategy(new CreditCardPayment(out));
            else { out.println("Unknown payment method."); continue; }
            if (order.pay(in)) {
                out.println("Payment has been successful.");
                return true;
            }
            out.println("Payment failed. Try again or cancel.");
        }
    }
}
