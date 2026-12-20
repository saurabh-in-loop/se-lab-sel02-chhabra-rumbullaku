# Lab 3 shop

The shop reads all 14 rows from ProductData.ITEMS. The group paths determine the tree at startup. Prices and order totals use integer cents. For example, 7590 means €75.90.

## Run with JDK 21

In this directory run the following commands in Git Bash or a terminal with wildcard expansion.

```bash
javac -encoding UTF-8 -d out src/de/haw/hamburg/sel/ex_ecommerce/*.java
java -cp out de.haw.hamburg.sel.ex_ecommerce.CatalogueTest
java -cp out de.haw.hamburg.sel.ex_ecommerce.Demo
```

Use only the simulated payment data below. The program does not connect to a real payment system.

| Input | Result |
|---|---|
| 0 | All 14 products |
| 1 | Motherboards, numbers 1 to 4 |
| 2, 3 or 4 | All CPUs, Intel only or AMD only |
| 5, 6 or 7 | All drives, PC drives or laptop drives |
| 8 | Pay for the current order |
| 9 | Cancel the order |

## Sample order

Enter each value separately. Select `7`, then `14`, then `2` for two laptop drives. Select `3`, then `5`, then `1` for one Pentium. Select `8` to check out. The total is €231.70.

- For PayPal, enter `1`, then the test email `studi@haw.de` and password `Passw0rd` (zero after the w).
- For a card, enter `2`, then `4111111111111111`, `12/29`, and `123`. The simulated limit is €1,000 per payment. Validation checks the input format only.
- After a failed payment, choose a method again. The order total stays unchanged. Enter `0` at the payment prompt to cancel.

## Where the patterns are implemented

`Order` is the Strategy context. `PaymentStrategy` defines payment. `CreditCardPayment` and `PayPalPayment` implement the two algorithms. Only the menu selects the method.

`CatalogueComponent` is the shared Component. `Product` is the Leaf. `ProductGroup` is the Composite. The group calls `forEachProduct()` on every child. Each leaf passes its original ProductData row to the visitor exactly once. The products() method collects those rows into an immutable list. `CatalogueMenu.list()` uses the selected node and keeps only the displayed IDs available for purchase. The menu gets its choices from `forEachGroup()`. Adding a deeper group needs no menu changes. The view and checkout numbers follow the generated group list. Product IDs stay fixed.

This AI-assisted worked example includes the Composite design and traversal. See the Lab 3 section of PROMPTS.md.
