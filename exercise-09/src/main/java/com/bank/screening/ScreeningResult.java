package com.bank.screening;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ScreeningResult {
    private final String applicationId;
    private final ScreeningDecision decision;
    private final List<String> reasons;
    private final List<String> passedChecks;

    public ScreeningResult(
            String applicationId,
            ScreeningDecision decision,
            List<String> reasons,
            List<String> passedChecks
    ) {
        this.applicationId = Objects.requireNonNull(applicationId);
        this.decision = Objects.requireNonNull(decision);
        this.reasons = Collections.unmodifiableList(new ArrayList<>(reasons));
        this.passedChecks = Collections.unmodifiableList(new ArrayList<>(passedChecks));
    }

    public String getApplicationId() {
        return applicationId;
    }

    public ScreeningDecision getDecision() {
        return decision;
    }

    public List<String> getReasons() {
        return reasons;
    }

    public List<String> getPassedChecks() {
        return passedChecks;
    }

    public boolean hasReason(String fragment) {
        for (String reason : reasons) {
            if (reason.contains(fragment)) {
                return true;
            }
        }
        return false;
    }
}
