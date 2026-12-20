package de.haw.hamburg.sel.ex_ecommerce;

import java.io.*;
import java.util.*;

/** Java 21 tests against the real tree and menu. No external test libraries are required. */
public final class CatalogueTest {
    private static void check(boolean ok, String detail) {
        if (!ok) throw new AssertionError(detail);
    }
    private static BufferedReader input(String steps) {
        return new BufferedReader(new StringReader(steps.replace(' ', '\n') + "\n"));
    }
    private static String shop(ProductGroup root, String steps, int expected, boolean paid)
            throws IOException {
        var bytes = new ByteArrayOutputStream();
        var menu = new CatalogueMenu(root, input(steps), new PrintStream(bytes));
        Order order = menu.select();
        check((order == null ? -1 : order.getTotalCost()) == expected, "Order total " + steps);
        if (order != null) {
            check(menu.pay(order) == paid, "Payment status " + steps);
            check(order.getTotalCost() == expected && order.isClosed() == paid, "Order state");
            if (paid) {
                check(!order.pay(input("")), "Duplicate charge");
                try {
                    order.add(new ProductData(1, "Extra", "Extra", 1), 1);
                    throw new AssertionError("Closed order changed");
                } catch (IllegalStateException expectedFailure) { /* Required behaviour. */ }
            }
        }
        String text = bytes.toString();
        int successes = text.split("Payment has been successful", -1).length - 1;
        check(successes == (paid ? 1 : 0), "Number of successful checkouts");
        return text;
    }
    public static void main(String[] args) throws IOException {
        ProductGroup root = Catalogue.create();
        Map<String, ProductGroup> groups = new LinkedHashMap<>();
        root.forEachGroup("", groups::put);
        String[] paths = {"Product", "Product/Motherboard", "Product/CPU", "Product/CPU/Intel",
            "Product/CPU/AMD", "Product/HDD", "Product/HDD/PC", "Product/HDD/Laptop"};
        check(new ArrayList<>(groups.keySet()).equals(Arrays.asList(paths)), "Group menu");
        int[][] ranges = {{1,14}, {1,4}, {5,11}, {5,8}, {9,11}, {12,14}, {12,13}, {14,14}};
        int[] cents = {5990,9990,12990,16990,7990,21990,29990,66990,17990,31990,69990,6590,11990,7590};
        var all = root.products();
        check(all.equals(ProductData.ITEMS), "All supplied rows occur exactly once in order");
        check(new Product(ProductData.ITEMS.get(4)).products().equals(List.of(ProductData.ITEMS.get(4))),
              "Leaf keeps the original row");
        check(all.size() == 14 && all.stream().mapToInt(ProductData::cents).sum() == 319060, "Data");
        for (int i=0; i<paths.length; i++) {
            var products = groups.get(paths[i]).products();
            int first = ranges[i][0], last = ranges[i][1];
            check(products.size() == last-first+1, "Group size");
            for (int n=first; n<=last; n++) {
                ProductData product = products.get(n-first);
                check(product.number() == n && product.cents() == cents[n-1], "ID or price " + n);
            }
            String text = shop(root, i+" "+first+" 1 8 0", cents[first-1], false);
            for (ProductData p : all) {
                check(text.contains(p.name()) == products.contains(p), "Menu contents " + paths[i]);
            }
            System.out.printf("PASS  %-20s  %2d items  IDs %d to %d%n", paths[i], products.size(), first, last);
        }

        ProductData extra = new ProductData(77, "HDD/Laptop/Portable", "Extra drive", 1234);
        Product leaf = new Product(extra);
        ProductGroup deep = Catalogue.from(List.of(extra));
        check(deep.products().equals(leaf.products()), "Single leaf at depth three");
        check(shop(deep, "3 77 2 4 0", 2468, false).contains("Product/HDD/Laptop/Portable"),
              "Menu automatically includes a deeper group");
        System.out.println("PASS  New Portable subgroup, ID 77, quantity 2, total 24.68 EUR.");

        var extendedRows = new ArrayList<>(ProductData.ITEMS);
        extendedRows.add(extra);
        var extended = Catalogue.from(extendedRows);
        check(extended.products().size() == 15, "Additional product count");
        check(shop(extended, "8 77 2 9 0", 2468, false).contains("Product/HDD/Laptop/Portable"),
              "Menu finds a new subgroup alongside existing products");
        check(shop(extended, "5 77 1 9 0", 1234, false).contains("Extra drive"),
              "Parent HDD includes new descendant");
        for (var badRows : List.of(List.of(extra, extra),
                List.of(new ProductData(15, "CPU//Bad", "Invalid", 100)))) {
            try {
                Catalogue.from(badRows);
                throw new AssertionError("Invalid catalogue accepted");
            } catch (IllegalArgumentException expected) { /* Required behaviour. */ }
        }
        System.out.println("PASS  New group alongside existing rows, parent listing and input validation.");

        String card = "2 4111111111111111 12/29 123";
        String paypal = "1 studi@haw.de Passw0rd";
        String twoGroups = shop(root, "7 14 2 3 5 1 8 "+card, 23170, true);
        check(twoGroups.contains("Paying 231.70 EUR using credit card."), "Card amount");
        check(shop(root,"0 1 1 8 "+paypal,5990,true).contains("59.90 EUR using PayPal."), "PayPal");
        check(shop(root,"4 9 1 8 1 bad bad "+paypal,17990,true).contains("Payment failed."), "Retry");
        check(shop(root,"2 8 2 8 "+card+" "+paypal,133980,true).contains("Payment failed."), "Limit");
        check(shop(root,"7 14 1 8 2 123 99/99 12 "+paypal,7590,true).contains("Payment failed."), "Card format");
        System.out.println("PASS  Card, PayPal, two-group order, failed login, card limit, switch and retry.");
        String errors = shop(root,"bad 99 8 7 6 14 0 7 14 1 8 0",7590,false);
        for (String phrase : List.of("whole number","Unknown view","Choose a product first",
                "number from this listing", "Quantity must be positive")) {
            check(errors.contains(phrase), phrase);
        }
        check(shop(root,"0 1 1 7 14 2147483647 8 0",5990,false).contains("Quantity too large"), "Overflow");
        shop(root,"9",-1,false);
        shop(root,"0 0",-1,false);
        shop(root,"0 14 1 8",7590,false);
        shop(new ProductGroup("Empty"),"0 2",-1,false);
        try {
            new CatalogueMenu(new ProductGroup("Duplicate",leaf,leaf), input(""), System.out);
            throw new AssertionError("Duplicate product number accepted");
        } catch (IllegalArgumentException expected) { /* Required behaviour. */ }
        System.out.println("PASS  Input validation, empty branch, overflow, duplicate IDs, cancellation and EOF.");
        System.out.println("All catalogue and payment checks passed.");
    }
}
