package com.warehouse.ops;

public final class UndoService {
    private final WarehouseOpsService opsService;
    private final ReverseHelpers reverseHelpers;

    public UndoService(WarehouseOpsService opsService, ReverseHelpers reverseHelpers) {
        this.opsService = opsService;
        this.reverseHelpers = reverseHelpers;
    }

    public void undoLast() {
        undoLast(1);
    }

    public void undoLast(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("count must be positive");
        }
        for (int i = 0; i < count; i++) {
            String line = opsService.auditLog().removeLast();
            reverseFromAuditLine(line);
        }
    }

    private void reverseFromAuditLine(String line) {
        String[] parts = line.split("\\|", 3);
        if (parts.length < 3) {
            throw new IllegalStateException("Corrupt audit line: " + line);
        }
        String actionType = parts[1];
        String details = parts[2];
        String[] fields = details.split(";");

        switch (actionType) {
            case "RECEIVE" -> {
                String sku = fields[0];
                int qty = Integer.parseInt(fields[1]);
                BinLocation bin = parseBin(fields[2]);
                reverseHelpers.reverseReceive(opsService, sku, qty, bin);
            }
            case "MOVE" -> {
                String sku = fields[0];
                int qty = Integer.parseInt(fields[1]);
                BinLocation from = parseBin(fields[2]);
                BinLocation to = parseBin(fields[3]);
                reverseHelpers.reverseMove(opsService, sku, qty, from, to);
            }
            case "WRITE_OFF" -> {
                String sku = fields[0];
                int qty = Integer.parseInt(fields[1]);
                BinLocation bin = parseBin(fields[2]);
                reverseHelpers.reverseWriteOff(opsService, sku, qty, bin);
            }
            case "RECOUNT" -> {
                String sku = fields[0];
                BinLocation bin = parseBin(fields[1]);
                int previous = Integer.parseInt(fields[2]);
                int counted = Integer.parseInt(fields[3]);
                reverseHelpers.reverseRecount(opsService, sku, bin, previous, counted);
            }
            default -> throw new IllegalStateException("Unknown audit action: " + actionType);
        }
    }

    private BinLocation parseBin(String code) {
        String[] bits = code.split("-");
        if (bits.length != 3) {
            throw new IllegalStateException("Bad bin code in audit: " + code);
        }
        return new BinLocation(bits[0], bits[1], bits[2]);
    }
}
