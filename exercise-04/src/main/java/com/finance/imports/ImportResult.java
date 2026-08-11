package com.finance.imports;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ImportResult {

    private final int acceptedCount;
    private final int rejectedCount;
    private final List<String> rejectionReasons;

    public ImportResult(int acceptedCount, int rejectedCount, List<String> rejectionReasons) {
        this.acceptedCount = acceptedCount;
        this.rejectedCount = rejectedCount;
        this.rejectionReasons = List.copyOf(rejectionReasons);
    }

    public int getAcceptedCount() {
        return acceptedCount;
    }

    public int getRejectedCount() {
        return rejectedCount;
    }

    public List<String> getRejectionReasons() {
        return rejectionReasons;
    }

    public static ImportResult empty() {
        return new ImportResult(0, 0, new ArrayList<>());
    }
}
