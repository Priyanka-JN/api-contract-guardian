package com.guardian.apicontractguardian.contract;

import java.util.Map;

public class ContractComparisonRequest {

    private Map<String, String> oldContract;
    private Map<String, String> newContract;

    public ContractComparisonRequest() {
    }

    public Map<String, String> getOldContract() {
        return oldContract;
    }

    public void setOldContract(Map<String, String> oldContract) {
        this.oldContract = oldContract;
    }

    public Map<String, String> getNewContract() {
        return newContract;
    }

    public void setNewContract(Map<String, String> newContract) {
        this.newContract = newContract;
    }
}
