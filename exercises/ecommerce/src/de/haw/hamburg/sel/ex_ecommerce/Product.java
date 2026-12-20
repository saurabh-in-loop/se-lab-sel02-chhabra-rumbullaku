package de.haw.hamburg.sel.ex_ecommerce;

import java.util.function.Consumer;

/** Leaf. Each product refers to exactly one row of the supplied catalogue. */
public record Product(ProductData data) implements CatalogueComponent {
    public Product {
        if (data == null || data.number() < 1 || data.cents() < 1
                || data.name() == null || data.name().isBlank()) {
            throw new IllegalArgumentException("Invalid product");
        }
    }

    @Override public void forEachProduct(Consumer<ProductData> visit) {
        visit.accept(data);
    }
}
