package com.marketplace.orders;

import java.util.List;

public final class MarketplaceApp {
    private MarketplaceApp() {
    }

    public static OrderService createDefaultService(
            OrderRepository repository,
            InventoryLedger inventory,
            CustomerMailer mailer,
            PaymentCaptureBook payments
    ) {
        return new OrderService(repository, inventory, mailer, payments, new OrderIdGenerator());
    }

    public static void seedCatalog(InventoryLedger inventory) {
        inventory.stock("SKU-TEE", 100);
        inventory.stock("SKU-MUG", 50);
        inventory.stock("SKU-BAG", 25);
    }

    public static List<OrderLine> sampleCart() {
        return List.of(
                new OrderLine("SKU-TEE", 2, java.math.BigDecimal.valueOf(19.99)),
                new OrderLine("SKU-MUG", 1, java.math.BigDecimal.valueOf(12.50))
        );
    }
}
