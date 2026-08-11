package com.bank.screening;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ScreeningAuditJournal {
    private final List<String> entries = new ArrayList<>();

    public void record(String applicationId, String decision, List<String> reasons) {
        entries.add(applicationId + "|" + decision + "|" + String.join(";", reasons));
    }

    public List<String> entries() {
        return Collections.unmodifiableList(entries);
    }

    public int size() {
        return entries.size();
    }
}
