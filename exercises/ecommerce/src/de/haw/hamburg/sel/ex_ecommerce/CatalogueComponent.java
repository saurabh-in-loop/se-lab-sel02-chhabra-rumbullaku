package de.haw.hamburg.sel.ex_ecommerce;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Component. A single product and a whole group support the same listing operation. */
public interface CatalogueComponent {
    void forEachProduct(Consumer<ProductData> visit);

    default List<ProductData> products() {
        List<ProductData> result = new ArrayList<>();
        forEachProduct(result::add);
        return List.copyOf(result);
    }

    // Only groups have submenus. A leaf adds no group entries.
    default void forEachGroup(String prefix, BiConsumer<String, ProductGroup> visit) {}
}
