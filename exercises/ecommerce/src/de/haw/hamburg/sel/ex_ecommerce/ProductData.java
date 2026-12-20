package de.haw.hamburg.sel.ex_ecommerce;

import java.util.List;

/**
 * Product data from the Lab 3 handout, R2, pages 5–6.
 * Each row has a fixed product number. Prices are in euro cents.
 */
record ProductData(int number, String groupPath, String name, int cents) {
    static final List<ProductData> ITEMS = List.of(
        new ProductData(1, "Motherboard", "AMD AM3+ Biostar A960D+ V3 MATX DDR3, USB 2.0", 5990),
        new ProductData(2, "Motherboard", "AMD AM3+ Asrock 970 Pro3 R2.0 ATX DDR3, USB 3.0", 9990),
        new ProductData(3, "Motherboard", "Intel 1151 Asrock Z390 Pro4, ATX, DDR4, USB3.0", 12990),
        new ProductData(4, "Motherboard", "Intel 1200 Asrock Z490 Phantom Gaming 4, DDR4", 16990),
        new ProductData(5, "CPU/Intel", "Intel Pentium G4560 3,5GHz Sockel 1151, Box", 7990),
        new ProductData(6, "CPU/Intel", "Intel Core i5-8400, 6x 2,8 GHz, Sockel 1151 V2 Box", 21990),
        new ProductData(7, "CPU/Intel", "Intel Core i7-9700, 8x 3,0 GHz, Sockel 1151 V2, Box", 29990),
        new ProductData(8, "CPU/Intel", "Intel Core i9-10900K BOX 10x3,7GHz, Sockel 1200 Box", 66990),
        new ProductData(9, "CPU/AMD", "AM4 AMD Ryzen 5 3400G 4x 3,7GHz Box", 17990),
        new ProductData(10, "CPU/AMD", "AM4 AMD Ryzen 7 3700X 8x 3,6GHz, Box", 31990),
        new ProductData(11, "CPU/AMD", "AM4 AMD Ryzen 9 5900X 12x 3,70GHz Box", 69990),
        new ProductData(12, "HDD/PC", "2 TB Seagate ST2000DM008, 256MB, 7200 U./Min.", 6590),
        new ProductData(13, "HDD/PC", "4 TB Western Digital WD40EFRX \"Red\" SATA3", 11990),
        new ProductData(14, "HDD/Laptop", "2 TB Seagate ST2000LM015, 128MB, 5400 U/Min.", 7590)
    );
}
