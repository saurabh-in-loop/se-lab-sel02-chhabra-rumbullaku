package de.haw.hamburg.sel.ex_ecommerce;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Composite. Immutable children may be products or other groups. */
public record ProductGroup(String name, List<CatalogueComponent> children)
        implements CatalogueComponent {
    public ProductGroup {
        if (name == null || name.isBlank() || name.contains("/"))
            throw new IllegalArgumentException("Invalid group name");
        children = List.copyOf(children);
    }

    public ProductGroup(String name, CatalogueComponent... children) {
        this(name, List.of(children));
    }

    // Recursive depth-first traversal. The caller never needs to know a node's depth.
    @Override public void forEachProduct(Consumer<ProductData> visit) {
        for (CatalogueComponent child : children) child.forEachProduct(visit);
    }

    // Visit each group once, before its subgroups, to build the list of menu choices.
    @Override public void forEachGroup(String prefix, BiConsumer<String, ProductGroup> visit) {
        String path = prefix.isEmpty() ? name : prefix + "/" + name;
        visit.accept(path, this);
        for (CatalogueComponent child : children) child.forEachGroup(path, visit);
    }
}
