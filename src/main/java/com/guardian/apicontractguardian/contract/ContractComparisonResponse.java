package com.guardian.apicontractguardian.contract;

import java.util.List;

public class ContractComparisonResponse {

    private boolean breaking;
    private List<String> changes;
    private RiskAssessment risk;

    public ContractComparisonResponse(
            boolean breaking,
            List<String> changes,
            RiskAssessment risk) {

        this.breaking = breaking;
        this.changes = changes;
        this.risk = risk;
    }

    public boolean isBreaking() {
        return breaking;
    }

    public List<String> getChanges() {
        return changes;
    }

    public RiskAssessment getRisk() {
        return risk;
    }
}