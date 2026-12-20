package de.haw.hamburg.sel.ex_ecommerce;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/** Entry point for catalogue selection and simulated checkout. */
public class Demo {
    public static void main(String[] args) throws IOException {
        var reader = new BufferedReader(new InputStreamReader(System.in));
        var menu = new CatalogueMenu(Catalogue.create(), reader, System.out);
        System.out.println("Computer shop - simulated payments only. Use test data.");
        Order order = menu.select();
        if (order != null && menu.pay(order)) System.out.println("Thank you. Goodbye!");
        else System.out.println("Order cancelled. No payment made.");
    }
}
