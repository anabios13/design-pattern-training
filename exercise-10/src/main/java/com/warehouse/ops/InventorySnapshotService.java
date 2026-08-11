package com.warehouse.ops;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class InventorySnapshotService {
    private final StockLedger stockLedger;
    private final BinMap binMap;

    public InventorySnapshotService(StockLedger stockLedger, BinMap binMap) {
        this.stockLedger = stockLedger;
        this.binMap = binMap;
    }

    public InventoryPicture capture() {
        return new InventoryPicture(stockLedger.snapshot(), binMap.snapshot());
    }

    public static final class InventoryPicture {
        private final java.util.Map<String, Integer> ledger;
        private final java.util.Map<String, java.util.Map<String, Integer>> bins;

        public InventoryPicture(
                java.util.Map<String, Integer> ledger,
                java.util.Map<String, java.util.Map<String, Integer>> bins
        ) {
            this.ledger = ledger;
            this.bins = bins;
        }

        public int ledgerQty(String sku) {
            return ledger.getOrDefault(sku, 0);
        }

        public int binQty(String binCode, String sku) {
            java.util.Map<String, Integer> contents = bins.get(binCode);
            if (contents == null) {
                return 0;
            }
            return contents.getOrDefault(sku, 0);
        }

        public List<String> skus() {
            List<String> keys = new ArrayList<>(ledger.keySet());
            Collections.sort(keys);
            return keys;
        }
    }
}
