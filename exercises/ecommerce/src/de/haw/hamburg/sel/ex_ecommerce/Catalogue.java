package de.haw.hamburg.sel.ex_ecommerce;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Builds the tree once. The menu never has to interpret group paths. */
public final class Catalogue {
    private Catalogue() {}

    public static ProductGroup create() {
        return from(ProductData.ITEMS);
    }

    static ProductGroup from(List<ProductData> rows) {
        Branch root = new Branch();
        Set<Integer> numbers = new HashSet<>();
        for (ProductData row : rows) {
            Product leaf = new Product(row);
            if (!numbers.add(row.number()))
                throw new IllegalArgumentException("Duplicate product number " + row.number());
            if (row.groupPath() == null) throw new IllegalArgumentException("Missing group path");
            Branch branch = root;
            for (String part : row.groupPath().split("/", -1)) {
                if (part.isBlank()) throw new IllegalArgumentException("Empty group name");
                branch = branch.groups.computeIfAbsent(part.trim(), key -> new Branch());
            }
            branch.items.add(leaf);
        }
        return root.build("Product");
    }

    // Preserve the order in which the data first introduces each category.
    private static final class Branch {
        final Map<String, Branch> groups = new LinkedHashMap<>();
        final List<Product> items = new ArrayList<>();

        ProductGroup build(String name) {
            List<CatalogueComponent> children = new ArrayList<>(items);
            groups.forEach((key, group) -> children.add(group.build(key)));
            return new ProductGroup(name, children);
        }
    }
}
