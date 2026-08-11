package com.marketplace.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceTest {

    private OrderRepository repository;
    private InventoryLedger inventory;
    private CustomerMailer mailer;
    private PaymentCaptureBook payments;
    private OrderService service;

    @BeforeEach
    void setUp() {
        repository = new OrderRepository();
        inventory = new InventoryLedger();
        mailer = new CustomerMailer();
        payments = new PaymentCaptureBook();
        MarketplaceApp.seedCatalog(inventory);
        service = MarketplaceApp.createDefaultService(repository, inventory, mailer, payments);
    }

    @Test
    void happyPathFromNewToDelivered() {
        Order order = service.placeOrder("buyer@example.com", MarketplaceApp.sampleCart());
        assertEquals(OrderStatus.NEW, order.getStatus());
        assertEquals(98, inventory.availableOf("SKU-TEE"));
        assertEquals(2, inventory.reservedOf("SKU-TEE"));

        service.applyEvent(order.getId(), OrderEvent.PAY, null);
        assertEquals(OrderStatus.PAID, repository.findById(order.getId()).orElseThrow().getStatus());
        assertTrue(payments.isCaptured(order.getId()));

        service.applyEvent(order.getId(), OrderEvent.START_PACKING, null);
        service.applyEvent(order.getId(), OrderEvent.SHIP, "TRK-9001");
        Order shipped = repository.findById(order.getId()).orElseThrow();
        assertEquals(OrderStatus.SHIPPED, shipped.getStatus());
        assertEquals("TRK-9001", shipped.getTrackingNumber());
        assertEquals(0, inventory.reservedOf("SKU-TEE"));
        assertTrue(inventory.getCommitLog().stream().anyMatch(s -> s.contains("SKU-TEE")));

        service.applyEvent(order.getId(), OrderEvent.DELIVER, null);
        assertEquals(OrderStatus.DELIVERED, repository.findById(order.getId()).orElseThrow().getStatus());

        assertTrue(mailer.getSent().stream().anyMatch(m -> m.subject().equals("Payment confirmed")));
        assertTrue(mailer.getSent().stream().anyMatch(m -> m.subject().equals("Order delivered")));
    }

    @Test
    void cancelFromNewReleasesReservation() {
        Order order = service.placeOrder("buyer@example.com",
                List.of(new OrderLine("SKU-BAG", 1, new BigDecimal("40.00"))));
        assertEquals(24, inventory.availableOf("SKU-BAG"));
        assertEquals(1, inventory.reservedOf("SKU-BAG"));

        service.applyEvent(order.getId(), OrderEvent.CANCEL, "changed mind");
        Order cancelled = repository.findById(order.getId()).orElseThrow();
        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
        assertEquals("changed mind", cancelled.getCancelReason());
        assertEquals(25, inventory.availableOf("SKU-BAG"));
        assertEquals(0, inventory.reservedOf("SKU-BAG"));
        assertFalse(payments.isAuthorized(order.getId()));
    }

    @Test
    void cancelFromPaidRefundsCapture() {
        Order order = service.placeOrder("buyer@example.com", MarketplaceApp.sampleCart());
        service.applyEvent(order.getId(), OrderEvent.PAY, null);
        service.applyEvent(order.getId(), OrderEvent.CANCEL, "out of stock elsewhere");

        Order cancelled = repository.findById(order.getId()).orElseThrow();
        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
        assertTrue(payments.isRefunded(order.getId()));
        assertEquals(100, inventory.availableOf("SKU-TEE"));
    }

    @Test
    void invalidTransitionsAreRejected() {
        Order order = service.placeOrder("buyer@example.com", MarketplaceApp.sampleCart());

        assertThrows(InvalidTransitionException.class,
                () -> service.applyEvent(order.getId(), OrderEvent.SHIP, null));
        assertThrows(InvalidTransitionException.class,
                () -> service.applyEvent(order.getId(), OrderEvent.DELIVER, null));

        service.applyEvent(order.getId(), OrderEvent.PAY, null);
        assertThrows(InvalidTransitionException.class,
                () -> service.applyEvent(order.getId(), OrderEvent.PAY, null));
        assertThrows(InvalidTransitionException.class,
                () -> service.applyEvent(order.getId(), OrderEvent.DELIVER, null));
    }

    @Test
    void returnFlowFromDelivered() {
        Order order = service.placeOrder("buyer@example.com",
                List.of(new OrderLine("SKU-MUG", 1, new BigDecimal("12.50"))));
        service.applyEvent(order.getId(), OrderEvent.PAY, null);
        service.applyEvent(order.getId(), OrderEvent.START_PACKING, null);
        service.applyEvent(order.getId(), OrderEvent.SHIP, "TRK-1");
        service.applyEvent(order.getId(), OrderEvent.DELIVER, null);

        int availableBeforeReturn = inventory.availableOf("SKU-MUG");
        service.applyEvent(order.getId(), OrderEvent.REQUEST_RETURN, "cracked");
        assertEquals(OrderStatus.RETURN_REQUESTED,
                repository.findById(order.getId()).orElseThrow().getStatus());

        service.applyEvent(order.getId(), OrderEvent.COMPLETE_RETURN, null);
        Order returned = repository.findById(order.getId()).orElseThrow();
        assertEquals(OrderStatus.RETURNED, returned.getStatus());
        assertTrue(payments.isRefunded(order.getId()));
        assertEquals(availableBeforeReturn + 1, inventory.availableOf("SKU-MUG"));
    }

    @Test
    void returnCanBeRequestedFromShipped() {
        Order order = service.placeOrder("buyer@example.com", MarketplaceApp.sampleCart());
        service.applyEvent(order.getId(), OrderEvent.PAY, null);
        service.applyEvent(order.getId(), OrderEvent.START_PACKING, null);
        service.applyEvent(order.getId(), OrderEvent.SHIP, "TRK-2");

        service.applyEvent(order.getId(), OrderEvent.REQUEST_RETURN, "wrong size");
        assertEquals(OrderStatus.RETURN_REQUESTED,
                repository.findById(order.getId()).orElseThrow().getStatus());
        assertEquals("wrong size", repository.findById(order.getId()).orElseThrow().getReturnReason());
    }

    @Test
    void terminalStatusesRejectFurtherEvents() {
        Order order = service.placeOrder("buyer@example.com", MarketplaceApp.sampleCart());
        service.applyEvent(order.getId(), OrderEvent.CANCEL, null);

        assertThrows(InvalidTransitionException.class,
                () -> service.applyEvent(order.getId(), OrderEvent.PAY, null));
    }
}
