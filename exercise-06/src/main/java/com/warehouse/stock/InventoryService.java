package com.warehouse.stock;

import java.util.Objects;

public class InventoryService {
    private final StockCatalog catalog;
    private final ProcurementService procurement;
    private final ShelfLabelPrinter shelfLabelPrinter;
    private final SalesChannelSync salesChannelSync;
    private final ManagerSmsGateway managerSmsGateway;
    private final AnalyticsTracker analyticsTracker;
    private final String dutyManagerPhone;

    public InventoryService(
            StockCatalog catalog,
            ProcurementService procurement,
            ShelfLabelPrinter shelfLabelPrinter,
            SalesChannelSync salesChannelSync,
            ManagerSmsGateway managerSmsGateway,
            AnalyticsTracker analyticsTracker,
            String dutyManagerPhone
    ) {
        this.catalog = Objects.requireNonNull(catalog);
        this.procurement = Objects.requireNonNull(procurement);
        this.shelfLabelPrinter = Objects.requireNonNull(shelfLabelPrinter);
        this.salesChannelSync = Objects.requireNonNull(salesChannelSync);
        this.managerSmsGateway = Objects.requireNonNull(managerSmsGateway);
        this.analyticsTracker = Objects.requireNonNull(analyticsTracker);
        if (dutyManagerPhone == null || dutyManagerPhone.isBlank()) {
            throw new IllegalArgumentException("dutyManagerPhone is required");
        }
        this.dutyManagerPhone = dutyManagerPhone;
    }

    public StockItem receiveShipment(String sku, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        StockItem item = catalog.require(sku);
        int before = item.getQuantityOnHand();
        item.setQuantityOnHand(before + quantity);

        shelfLabelPrinter.printUpdatedLabel(item.getSku(), item.getName(), item.getQuantityOnHand());
        salesChannelSync.pushAvailability(item.getSku(), item.getQuantityOnHand());
        analyticsTracker.trackStockChange(item.getSku(), quantity, item.getQuantityOnHand(),
                StockMutationSource.SHIPMENT_RECEIPT);
        if (item.getQuantityOnHand() <= item.getReorderThreshold()) {
            procurement.requestReorder(item.getSku(), item.getReorderQuantity(), item.getQuantityOnHand());
            managerSmsGateway.notifyLowStock(dutyManagerPhone, item.getSku(), item.getQuantityOnHand());
        }

        return item;
    }

    public StockItem sellUnits(String sku, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        StockItem item = catalog.require(sku);
        int before = item.getQuantityOnHand();
        if (before < quantity) {
            throw new IllegalStateException("insufficient stock for " + sku);
        }
        item.setQuantityOnHand(before - quantity);

        shelfLabelPrinter.printUpdatedLabel(item.getSku(), item.getName(), item.getQuantityOnHand());
        salesChannelSync.pushAvailability(item.getSku(), item.getQuantityOnHand());
        analyticsTracker.trackStockChange(item.getSku(), -quantity, item.getQuantityOnHand(),
                StockMutationSource.SALE);
        if (item.getQuantityOnHand() <= item.getReorderThreshold()) {
            procurement.requestReorder(item.getSku(), item.getReorderQuantity(), item.getQuantityOnHand());
            managerSmsGateway.notifyLowStock(dutyManagerPhone, item.getSku(), item.getQuantityOnHand());
        }

        return item;
    }

    public StockItem adjustManual(String sku, int delta) {
        if (delta == 0) {
            throw new IllegalArgumentException("delta must not be zero");
        }
        StockItem item = catalog.require(sku);
        int before = item.getQuantityOnHand();
        int after = before + delta;
        if (after < 0) {
            throw new IllegalStateException("adjustment would make stock negative for " + sku);
        }
        item.setQuantityOnHand(after);

        shelfLabelPrinter.printUpdatedLabel(item.getSku(), item.getName(), item.getQuantityOnHand());
        salesChannelSync.pushAvailability(item.getSku(), item.getQuantityOnHand());
        analyticsTracker.trackStockChange(item.getSku(), delta, item.getQuantityOnHand(),
                StockMutationSource.MANUAL_ADJUSTMENT);
        if (item.getQuantityOnHand() <= item.getReorderThreshold()) {
            procurement.requestReorder(item.getSku(), item.getReorderQuantity(), item.getQuantityOnHand());
            managerSmsGateway.notifyLowStock(dutyManagerPhone, item.getSku(), item.getQuantityOnHand());
        }

        return item;
    }
}
