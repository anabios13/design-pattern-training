package com.finance.imports;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LedgerWriter {

    private final List<StatementRow> ledger = new ArrayList<>();

    public void persist(StatementRow row) {
        ledger.add(row);
    }

    public List<StatementRow> entries() {
        return Collections.unmodifiableList(ledger);
    }

    public void clear() {
        ledger.clear();
    }
}
