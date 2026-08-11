package com.warehouse.stock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ShelfLabelPrinter {
    private final List<String> printed = new ArrayList<>();

    public void printUpdatedLabel(String sku, String name, int quantityOnHand) {
        printed.add(sku + "|" + name + "|" + quantityOnHand);
    }

    public List<String> getPrinted() {
        return Collections.unmodifiableList(printed);
    }

    public void clear() {
        printed.clear();
    }
}
