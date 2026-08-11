package com.commerce.regions;

public final class CommerceApp {
    private final CheckoutService checkoutService;
    private final RefundService refundService;
    private final CreditNoteService creditNoteService;

    public CommerceApp(
            CheckoutService checkoutService,
            RefundService refundService,
            CreditNoteService creditNoteService
    ) {
        this.checkoutService = checkoutService;
        this.refundService = refundService;
        this.creditNoteService = creditNoteService;
    }

    public static CommerceApp create() {
        DocumentIdGenerator ids = new DocumentIdGenerator();
        return new CommerceApp(
                new CheckoutService(ids),
                new RefundService(ids),
                new CreditNoteService(ids)
        );
    }

    public CheckoutService checkout() {
        return checkoutService;
    }

    public RefundService refunds() {
        return refundService;
    }

    public CreditNoteService creditNotes() {
        return creditNoteService;
    }

    public static void main(String[] args) {
        CommerceApp app = create();
        Cart cart = new Cart("C1", RegionCodes.EU, "EUR");
        cart.addLine("SKU-1", "Lamp", MoneyAmount.of("100.00", "EUR"), 1);
        System.out.println(app.checkout().checkout(cart).getInvoiceText());
    }
}
