package com.warehouse.ops;

public final class WarehouseConsole {
    private final WarehouseOpsService opsService;
    private final UndoService undoService;
    private final InventorySnapshotService snapshotService;
    private final BinDirectory binDirectory;
    private final MovementGuard movementGuard;

    public WarehouseConsole(
            WarehouseOpsService opsService,
            UndoService undoService,
            InventorySnapshotService snapshotService,
            BinDirectory binDirectory,
            MovementGuard movementGuard
    ) {
        this.opsService = opsService;
        this.undoService = undoService;
        this.snapshotService = snapshotService;
        this.binDirectory = binDirectory;
        this.movementGuard = movementGuard;
    }

    public static WarehouseConsole createDefault() {
        StockLedger ledger = new StockLedger();
        BinMap binMap = new BinMap();
        BinDirectory directory = new BinDirectory();
        OpsAuditLog auditLog = new OpsAuditLog();
        MovementGuard guard = new MovementGuard();
        WarehouseOpsService ops = new WarehouseOpsService(ledger, binMap, directory, auditLog, guard);
        ReverseHelpers helpers = new ReverseHelpers();
        UndoService undo = new UndoService(ops, helpers);
        InventorySnapshotService snapshots = new InventorySnapshotService(ledger, binMap);
        return new WarehouseConsole(ops, undo, snapshots, directory, guard);
    }

    public void registerBin(BinLocation location) {
        binDirectory.register(location);
    }

    public void allowSku(String sku) {
        movementGuard.allowSku(sku);
    }

    public WarehouseOpsService ops() {
        return opsService;
    }

    public UndoService undo() {
        return undoService;
    }

    public InventorySnapshotService snapshots() {
        return snapshotService;
    }

    public static void main(String[] args) {
        WarehouseConsole console = createDefault();
        BinLocation a1 = new BinLocation("A", "01", "01");
        console.registerBin(a1);
        console.allowSku("SKU-1");
        console.ops().receive("SKU-1", 10, a1);
        System.out.println(console.snapshots().capture().ledgerQty("SKU-1"));
    }
}
