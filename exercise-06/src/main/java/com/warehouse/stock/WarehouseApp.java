package com.warehouse.stock;

public final class WarehouseApp {
    private WarehouseApp() {
    }

    public static InventoryService wireDefault(
            StockCatalog catalog,
            ProcurementService procurement,
            ShelfLabelPrinter shelfLabelPrinter,
            SalesChannelSync salesChannelSync,
            ManagerSmsGateway managerSmsGateway,
            AnalyticsTracker analyticsTracker
    ) {
        return new InventoryService(
                catalog,
                procurement,
                shelfLabelPrinter,
                salesChannelSync,
                managerSmsGateway,
                analyticsTracker,
                "+15550001111"
        );
    }

    public static void seedDemoCatalog(StockCatalog catalog) {
        catalog.put(new StockItem("WH-BOLT-M6", "Bolt M6", 40, 15, 100));
        catalog.put(new StockItem("WH-NUT-M6", "Nut M6", 12, 20, 80));
        catalog.put(new StockItem("WH-WASHER", "Washer", 200, 50, 150));
    }
}
