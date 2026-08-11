package com.warehouse.ops;

public final class WarehouseOpsService {
    private final StockLedger stockLedger;
    private final BinMap binMap;
    private final BinDirectory binDirectory;
    private final OpsAuditLog auditLog;
    private final MovementGuard movementGuard;

    public WarehouseOpsService(
            StockLedger stockLedger,
            BinMap binMap,
            BinDirectory binDirectory,
            OpsAuditLog auditLog,
            MovementGuard movementGuard
    ) {
        this.stockLedger = stockLedger;
        this.binMap = binMap;
        this.binDirectory = binDirectory;
        this.auditLog = auditLog;
        this.movementGuard = movementGuard;
    }

    public void receive(String sku, int quantity, BinLocation destination) {
        binDirectory.requireKnown(destination);
        movementGuard.validateSku(sku);
        stockLedger.increase(sku, quantity);
        binMap.add(destination, sku, quantity);
        auditLog.append("RECEIVE", sku + ";" + quantity + ";" + destination.code());
    }

    public void move(String sku, int quantity, BinLocation from, BinLocation to) {
        binDirectory.requireKnown(from);
        binDirectory.requireKnown(to);
        movementGuard.validateSku(sku);
        if (from.equals(to)) {
            throw new IllegalArgumentException("Source and destination bins must differ");
        }
        if (binMap.quantityAt(from, sku) < quantity) {
            throw new InsufficientStockException("Cannot move " + quantity + " of " + sku + " from " + from.code());
        }
        binMap.remove(from, sku, quantity);
        binMap.add(to, sku, quantity);
        auditLog.append("MOVE", sku + ";" + quantity + ";" + from.code() + ";" + to.code());
    }

    public void writeOff(String sku, int quantity, BinLocation location, String reasonCode) {
        binDirectory.requireKnown(location);
        movementGuard.validateSku(sku);
        if (binMap.quantityAt(location, sku) < quantity) {
            throw new InsufficientStockException("Cannot write off " + quantity + " of " + sku);
        }
        binMap.remove(location, sku, quantity);
        stockLedger.decrease(sku, quantity);
        auditLog.append("WRITE_OFF", sku + ";" + quantity + ";" + location.code() + ";" + reasonCode);
    }

    public void recount(String sku, BinLocation location, int countedQuantity) {
        binDirectory.requireKnown(location);
        movementGuard.validateSku(sku);
        int previousInBin = binMap.quantityAt(location, sku);
        int ledgerBefore = stockLedger.quantityOf(sku);
        int delta = countedQuantity - previousInBin;
        binMap.put(location, sku, countedQuantity);
        int ledgerAfter = ledgerBefore + delta;
        if (ledgerAfter < 0) {
            throw new IllegalStateException("Recount would make ledger negative for " + sku);
        }
        stockLedger.setExact(sku, ledgerAfter);
        auditLog.append("RECOUNT", sku + ";" + location.code() + ";" + previousInBin + ";" + countedQuantity);
    }

    public StockLedger stockLedger() {
        return stockLedger;
    }

    public BinMap binMap() {
        return binMap;
    }

    public OpsAuditLog auditLog() {
        return auditLog;
    }
}
