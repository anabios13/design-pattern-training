package com.marketplace.orders;

import java.util.List;
import java.util.Objects;

public class OrderService {
    private final OrderRepository repository;
    private final InventoryLedger inventory;
    private final CustomerMailer mailer;
    private final PaymentCaptureBook payments;
    private final OrderIdGenerator idGenerator;

    public OrderService(
            OrderRepository repository,
            InventoryLedger inventory,
            CustomerMailer mailer,
            PaymentCaptureBook payments,
            OrderIdGenerator idGenerator
    ) {
        this.repository = Objects.requireNonNull(repository);
        this.inventory = Objects.requireNonNull(inventory);
        this.mailer = Objects.requireNonNull(mailer);
        this.payments = Objects.requireNonNull(payments);
        this.idGenerator = Objects.requireNonNull(idGenerator);
    }

    public Order placeOrder(String customerEmail, List<OrderLine> lines) {
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new IllegalArgumentException("customerEmail is required");
        }
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("lines are required");
        }
        String id = idGenerator.nextId();
        Order order = new Order(id, customerEmail, lines);
        for (OrderLine line : lines) {
            inventory.reserve(id, line.getSku(), line.getQuantity());
        }
        repository.save(order);
        mailer.send(customerEmail, "Order received", "Order " + id + " created");
        return order;
    }

    public Order applyEvent(String orderId, OrderEvent event, String detail) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId is required");
        }
        if (event == null) {
            throw new IllegalArgumentException("event is required");
        }
        Order order = repository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("unknown order: " + orderId));

        OrderStatus current = order.getStatus();

        switch (current) {
            case NEW:
                switch (event) {
                    case PAY:
                        payments.markAuthorized(order.getId(), order.totalAmount());
                        payments.markCaptured(order.getId());
                        order.setStatus(OrderStatus.PAID);
                        mailer.send(order.getCustomerEmail(), "Payment confirmed",
                                "Order " + order.getId() + " is paid");
                        break;
                    case CANCEL:
                        for (OrderLine line : order.getLines()) {
                            inventory.releaseReservation(order.getId(), line.getSku(), line.getQuantity());
                        }
                        order.setCancelReason(detail == null ? "cancelled by customer" : detail);
                        order.setStatus(OrderStatus.CANCELLED);
                        mailer.send(order.getCustomerEmail(), "Order cancelled",
                                "Order " + order.getId() + " was cancelled");
                        break;
                    case START_PACKING:
                    case SHIP:
                    case DELIVER:
                    case REQUEST_RETURN:
                    case COMPLETE_RETURN:
                        throw new InvalidTransitionException(
                                "cannot apply " + event + " while status is " + current);
                    default:
                        throw new InvalidTransitionException(
                                "unsupported event " + event + " for status " + current);
                }
                break;

            case PAID:
                switch (event) {
                    case START_PACKING:
                        order.setStatus(OrderStatus.PACKING);
                        mailer.send(order.getCustomerEmail(), "Packing started",
                                "Warehouse started packing order " + order.getId());
                        break;
                    case CANCEL:
                        for (OrderLine line : order.getLines()) {
                            inventory.releaseReservation(order.getId(), line.getSku(), line.getQuantity());
                        }
                        if (payments.isCaptured(order.getId())) {
                            payments.markRefunded(order.getId());
                        }
                        order.setCancelReason(detail == null ? "cancelled after payment" : detail);
                        order.setStatus(OrderStatus.CANCELLED);
                        mailer.send(order.getCustomerEmail(), "Order cancelled",
                                "Paid order " + order.getId() + " was cancelled and refunded");
                        break;
                    case PAY:
                    case SHIP:
                    case DELIVER:
                    case REQUEST_RETURN:
                    case COMPLETE_RETURN:
                        throw new InvalidTransitionException(
                                "cannot apply " + event + " while status is " + current);
                    default:
                        throw new InvalidTransitionException(
                                "unsupported event " + event + " for status " + current);
                }
                break;

            case PACKING:
                switch (event) {
                    case SHIP:
                        String tracking = detail == null || detail.isBlank()
                                ? "TRK-" + order.getId()
                                : detail;
                        order.setTrackingNumber(tracking);
                        for (OrderLine line : order.getLines()) {
                            inventory.commitReservation(order.getId(), line.getSku(), line.getQuantity());
                        }
                        order.setStatus(OrderStatus.SHIPPED);
                        mailer.send(order.getCustomerEmail(), "Order shipped",
                                "Order " + order.getId() + " shipped with " + tracking);
                        break;
                    case CANCEL:
                        for (OrderLine line : order.getLines()) {
                            inventory.releaseReservation(order.getId(), line.getSku(), line.getQuantity());
                        }
                        if (payments.isCaptured(order.getId())) {
                            payments.markRefunded(order.getId());
                        }
                        order.setCancelReason(detail == null ? "cancelled while packing" : detail);
                        order.setStatus(OrderStatus.CANCELLED);
                        mailer.send(order.getCustomerEmail(), "Order cancelled",
                                "Order " + order.getId() + " cancelled during packing");
                        break;
                    case PAY:
                    case START_PACKING:
                    case DELIVER:
                    case REQUEST_RETURN:
                    case COMPLETE_RETURN:
                        throw new InvalidTransitionException(
                                "cannot apply " + event + " while status is " + current);
                    default:
                        throw new InvalidTransitionException(
                                "unsupported event " + event + " for status " + current);
                }
                break;

            case SHIPPED:
                switch (event) {
                    case DELIVER:
                        order.setStatus(OrderStatus.DELIVERED);
                        mailer.send(order.getCustomerEmail(), "Order delivered",
                                "Order " + order.getId() + " was delivered");
                        break;
                    case REQUEST_RETURN:
                        order.setReturnReason(detail == null ? "customer return" : detail);
                        order.setStatus(OrderStatus.RETURN_REQUESTED);
                        mailer.send(order.getCustomerEmail(), "Return requested",
                                "Return opened for order " + order.getId());
                        break;
                    case PAY:
                    case START_PACKING:
                    case SHIP:
                    case CANCEL:
                    case COMPLETE_RETURN:
                        throw new InvalidTransitionException(
                                "cannot apply " + event + " while status is " + current);
                    default:
                        throw new InvalidTransitionException(
                                "unsupported event " + event + " for status " + current);
                }
                break;

            case DELIVERED:
                switch (event) {
                    case REQUEST_RETURN:
                        order.setReturnReason(detail == null ? "customer return" : detail);
                        order.setStatus(OrderStatus.RETURN_REQUESTED);
                        mailer.send(order.getCustomerEmail(), "Return requested",
                                "Return opened for delivered order " + order.getId());
                        break;
                    case PAY:
                    case START_PACKING:
                    case SHIP:
                    case DELIVER:
                    case CANCEL:
                    case COMPLETE_RETURN:
                        throw new InvalidTransitionException(
                                "cannot apply " + event + " while status is " + current);
                    default:
                        throw new InvalidTransitionException(
                                "unsupported event " + event + " for status " + current);
                }
                break;

            case RETURN_REQUESTED:
                switch (event) {
                    case COMPLETE_RETURN:
                        if (payments.isCaptured(order.getId()) && !payments.isRefunded(order.getId())) {
                            payments.markRefunded(order.getId());
                        }
                        for (OrderLine line : order.getLines()) {
                            inventory.stock(line.getSku(),
                                    inventory.availableOf(line.getSku()) + line.getQuantity());
                        }
                        order.setStatus(OrderStatus.RETURNED);
                        mailer.send(order.getCustomerEmail(), "Return completed",
                                "Order " + order.getId() + " was returned and refunded");
                        break;
                    case PAY:
                    case START_PACKING:
                    case SHIP:
                    case DELIVER:
                    case CANCEL:
                    case REQUEST_RETURN:
                        throw new InvalidTransitionException(
                                "cannot apply " + event + " while status is " + current);
                    default:
                        throw new InvalidTransitionException(
                                "unsupported event " + event + " for status " + current);
                }
                break;

            case CANCELLED:
            case RETURNED:
                throw new InvalidTransitionException(
                        "order " + order.getId() + " is terminal in status " + current);

            default:
                throw new InvalidTransitionException("unknown status " + current);
        }

        repository.save(order);
        return order;
    }
}
