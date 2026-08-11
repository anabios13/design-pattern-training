package com.warehouse.ops;

public final class ReverseHelpers {
    public void reverseReceive(WarehouseOpsService ops, String sku, int quantity, BinLocation destination) {
        ops.binMap().remove(destination, sku, quantity);
        ops.stockLedger().decrease(sku, quantity);
    }

    public void reverseMove(WarehouseOpsService ops, String sku, int quantity, BinLocation from, BinLocation to) {
        ops.binMap().remove(to, sku, quantity);
        ops.binMap().add(from, sku, quantity);
    }

    public void reverseWriteOff(WarehouseOpsService ops, String sku, int quantity, BinLocation location) {
        ops.binMap().add(location, sku, quantity);
        ops.stockLedger().increase(sku, quantity);
    }

    public void reverseRecount(WarehouseOpsService ops, String sku, BinLocation location, int previousInBin, int countedQuantity) {
        int delta = countedQuantity - previousInBin;
        ops.binMap().put(location, sku, previousInBin);
        int ledger = ops.stockLedger().quantityOf(sku) - delta;
        ops.stockLedger().setExact(sku, ledger);
    }

    public void reverseReceiveBroken(WarehouseOpsService ops, String sku, int quantity, BinLocation destination) {
        ops.binMap().remove(destination, sku, quantity);
    }
}
