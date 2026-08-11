package com.warehouse.stock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryServiceTest {

    private StockCatalog catalog;
    private ProcurementService procurement;
    private ShelfLabelPrinter shelfLabelPrinter;
    private SalesChannelSync salesChannelSync;
    private ManagerSmsGateway managerSmsGateway;
    private AnalyticsTracker analyticsTracker;
    private InventoryService service;

    @BeforeEach
    void setUp() {
        catalog = new StockCatalog();
        procurement = new ProcurementService();
        shelfLabelPrinter = new ShelfLabelPrinter();
        salesChannelSync = new SalesChannelSync();
        managerSmsGateway = new ManagerSmsGateway();
        analyticsTracker = new AnalyticsTracker();
        WarehouseApp.seedDemoCatalog(catalog);
        service = WarehouseApp.wireDefault(
                catalog, procurement, shelfLabelPrinter, salesChannelSync, managerSmsGateway, analyticsTracker);
    }

    @Test
    void receiveShipmentNotifiesAllDepartments() {
        service.receiveShipment("WH-BOLT-M6", 10);

        assertEquals(50, catalog.require("WH-BOLT-M6").getQuantityOnHand());
        assertEquals(1, shelfLabelPrinter.getPrinted().size());
        assertTrue(shelfLabelPrinter.getPrinted().get(0).contains("WH-BOLT-M6|Bolt M6|50"));
        assertEquals(1, salesChannelSync.getUpdates().size());
        assertEquals(50, salesChannelSync.getUpdates().get(0).quantityOnHand());
        assertEquals(1, analyticsTracker.getEvents().size());
        assertEquals(StockMutationSource.SHIPMENT_RECEIPT, analyticsTracker.getEvents().get(0).source());
        assertEquals(10, analyticsTracker.getEvents().get(0).delta());
        assertTrue(procurement.getRequests().isEmpty());
        assertTrue(managerSmsGateway.getMessages().isEmpty());
    }

    @Test
    void sellUnitsBelowThresholdTriggersReorderAndSms() {
        service.sellUnits("WH-NUT-M6", 1);

        assertEquals(11, catalog.require("WH-NUT-M6").getQuantityOnHand());
        assertEquals(1, procurement.getRequests().size());
        assertEquals("WH-NUT-M6", procurement.getRequests().get(0).sku());
        assertEquals(80, procurement.getRequests().get(0).quantity());
        assertEquals(1, managerSmsGateway.getMessages().size());
        assertTrue(managerSmsGateway.getMessages().get(0).contains("LOW:WH-NUT-M6:11"));
        assertEquals(1, shelfLabelPrinter.getPrinted().size());
        assertEquals(1, salesChannelSync.getUpdates().size());
        assertEquals(StockMutationSource.SALE, analyticsTracker.getEvents().get(0).source());
    }

    @Test
    void adjustManualAlsoNotifiesAndCanTriggerReorder() {
        service.adjustManual("WH-WASHER", -160);

        assertEquals(40, catalog.require("WH-WASHER").getQuantityOnHand());
        assertEquals(1, procurement.getRequests().size());
        assertEquals(1, managerSmsGateway.getMessages().size());
        assertEquals(1, shelfLabelPrinter.getPrinted().size());
        assertEquals(1, salesChannelSync.getUpdates().size());
        assertEquals(StockMutationSource.MANUAL_ADJUSTMENT, analyticsTracker.getEvents().get(0).source());
        assertEquals(-160, analyticsTracker.getEvents().get(0).delta());
    }

    @Test
    void allMutationApisNotifyDepartments() {
        service.receiveShipment("WH-BOLT-M6", 5);
        service.sellUnits("WH-BOLT-M6", 3);
        service.adjustManual("WH-BOLT-M6", -2);

        assertEquals(3, shelfLabelPrinter.getPrinted().size());
        assertEquals(3, salesChannelSync.getUpdates().size());
        assertEquals(3, analyticsTracker.getEvents().size());
        assertEquals(40, catalog.require("WH-BOLT-M6").getQuantityOnHand());
    }

    @Test
    void insufficientSaleIsRejectedWithoutSideEffects() {
        assertThrows(IllegalStateException.class, () -> service.sellUnits("WH-BOLT-M6", 500));
        assertTrue(shelfLabelPrinter.getPrinted().isEmpty());
        assertTrue(salesChannelSync.getUpdates().isEmpty());
        assertTrue(analyticsTracker.getEvents().isEmpty());
        assertTrue(procurement.getRequests().isEmpty());
    }
}
