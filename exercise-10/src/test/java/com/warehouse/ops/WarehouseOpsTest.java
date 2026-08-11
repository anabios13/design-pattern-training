package com.warehouse.ops;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WarehouseOpsTest {
    private WarehouseConsole console;
    private BinLocation binA;
    private BinLocation binB;

    @BeforeEach
    void setUp() {
        console = WarehouseConsole.createDefault();
        binA = new BinLocation("A", "01", "01");
        binB = new BinLocation("B", "02", "03");
        console.registerBin(binA);
        console.registerBin(binB);
        console.allowSku(SkuCatalog.BOLT);
        console.allowSku(SkuCatalog.NUT);
        console.allowSku(SkuCatalog.WASHER);
    }

    @Test
    void receiveIncreasesLedgerAndBin() {
        console.ops().receive(SkuCatalog.BOLT, 25, binA);
        assertEquals(25, console.ops().stockLedger().quantityOf(SkuCatalog.BOLT));
        assertEquals(25, console.ops().binMap().quantityAt(binA, SkuCatalog.BOLT));
        assertTrue(console.ops().auditLog().lastLine().contains("RECEIVE"));
    }

    @Test
    void moveTransfersBetweenBinsWithoutChangingLedger() {
        console.ops().receive(SkuCatalog.NUT, 40, binA);
        console.ops().move(SkuCatalog.NUT, 15, binA, binB);
        assertEquals(40, console.ops().stockLedger().quantityOf(SkuCatalog.NUT));
        assertEquals(25, console.ops().binMap().quantityAt(binA, SkuCatalog.NUT));
        assertEquals(15, console.ops().binMap().quantityAt(binB, SkuCatalog.NUT));
    }

    @Test
    void writeOffDecreasesLedgerAndBin() {
        console.ops().receive(SkuCatalog.WASHER, 20, binA);
        console.ops().writeOff(SkuCatalog.WASHER, 5, binA, ReasonCodes.DAMAGED);
        assertEquals(15, console.ops().stockLedger().quantityOf(SkuCatalog.WASHER));
        assertEquals(15, console.ops().binMap().quantityAt(binA, SkuCatalog.WASHER));
        assertTrue(console.ops().auditLog().lastLine().contains("WRITE_OFF"));
    }

    @Test
    void recountAdjustsLedgerByBinDelta() {
        console.ops().receive(SkuCatalog.BOLT, 10, binA);
        console.ops().recount(SkuCatalog.BOLT, binA, 8);
        assertEquals(8, console.ops().stockLedger().quantityOf(SkuCatalog.BOLT));
        assertEquals(8, console.ops().binMap().quantityAt(binA, SkuCatalog.BOLT));
        assertTrue(console.ops().auditLog().lastLine().contains("RECOUNT"));
    }

    @Test
    void undoReceiveRestoresEmptyState() {
        console.ops().receive(SkuCatalog.BOLT, 12, binA);
        console.undo().undoLast();
        assertEquals(0, console.ops().stockLedger().quantityOf(SkuCatalog.BOLT));
        assertEquals(0, console.ops().binMap().quantityAt(binA, SkuCatalog.BOLT));
        assertEquals(0, console.ops().auditLog().size());
    }

    @Test
    void undoMoveRestoresBinQuantities() {
        console.ops().receive(SkuCatalog.NUT, 30, binA);
        console.ops().move(SkuCatalog.NUT, 10, binA, binB);
        console.undo().undoLast();
        assertEquals(30, console.ops().binMap().quantityAt(binA, SkuCatalog.NUT));
        assertEquals(0, console.ops().binMap().quantityAt(binB, SkuCatalog.NUT));
        assertEquals(30, console.ops().stockLedger().quantityOf(SkuCatalog.NUT));
    }

    @Test
    void undoWriteOffRestoresStock() {
        console.ops().receive(SkuCatalog.WASHER, 18, binB);
        console.ops().writeOff(SkuCatalog.WASHER, 3, binB, ReasonCodes.EXPIRED);
        console.undo().undoLast();
        assertEquals(18, console.ops().stockLedger().quantityOf(SkuCatalog.WASHER));
        assertEquals(18, console.ops().binMap().quantityAt(binB, SkuCatalog.WASHER));
    }

    @Test
    void undoRecountRestoresPreviousCounts() {
        console.ops().receive(SkuCatalog.BOLT, 14, binA);
        console.ops().recount(SkuCatalog.BOLT, binA, 11);
        console.undo().undoLast();
        assertEquals(14, console.ops().stockLedger().quantityOf(SkuCatalog.BOLT));
        assertEquals(14, console.ops().binMap().quantityAt(binA, SkuCatalog.BOLT));
    }

    @Test
    void undoLastTwoOperationsInSequence() {
        console.ops().receive(SkuCatalog.BOLT, 20, binA);
        console.ops().move(SkuCatalog.BOLT, 5, binA, binB);
        console.ops().writeOff(SkuCatalog.BOLT, 2, binB, ReasonCodes.SHRINKAGE);
        console.undo().undoLast(2);
        assertEquals(20, console.ops().stockLedger().quantityOf(SkuCatalog.BOLT));
        assertEquals(20, console.ops().binMap().quantityAt(binA, SkuCatalog.BOLT));
        assertEquals(0, console.ops().binMap().quantityAt(binB, SkuCatalog.BOLT));
        assertEquals(1, console.ops().auditLog().size());
        assertTrue(console.ops().auditLog().lastLine().contains("RECEIVE"));
    }

    @Test
    void historyRecordsAllActionTypes() {
        console.ops().receive(SkuCatalog.NUT, 9, binA);
        console.ops().move(SkuCatalog.NUT, 2, binA, binB);
        console.ops().writeOff(SkuCatalog.NUT, 1, binA, ReasonCodes.DAMAGED);
        console.ops().recount(SkuCatalog.NUT, binB, 3);
        assertEquals(4, console.ops().auditLog().size());
        assertTrue(console.ops().auditLog().lines().get(0).contains("RECEIVE"));
        assertTrue(console.ops().auditLog().lines().get(1).contains("MOVE"));
        assertTrue(console.ops().auditLog().lines().get(2).contains("WRITE_OFF"));
        assertTrue(console.ops().auditLog().lines().get(3).contains("RECOUNT"));
    }

    @Test
    void moveFailsWhenSourceBinLacksQuantity() {
        console.ops().receive(SkuCatalog.BOLT, 4, binA);
        assertThrows(InsufficientStockException.class,
                () -> console.ops().move(SkuCatalog.BOLT, 5, binA, binB));
    }

    @Test
    void receiveFailsForUnknownBin() {
        BinLocation unknown = new BinLocation("Z", "99", "99");
        assertThrows(UnknownBinException.class,
                () -> console.ops().receive(SkuCatalog.BOLT, 1, unknown));
    }
}
