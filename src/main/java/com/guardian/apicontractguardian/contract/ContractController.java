package com.guardian.apicontractguardian.contract;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contracts")
public class ContractController {

    private final RiskAssessmentService riskAssessmentService;

    public ContractController(RiskAssessmentService riskAssessmentService) {
        this.riskAssessmentService = riskAssessmentService;
    }

    @PostMapping("/compare")
    public ContractComparisonResponse compareContracts(
            @RequestBody ContractComparisonRequest request) {

        Map<String, String> oldContract = request.getOldContract();
        Map<String, String> newContract = request.getNewContract();

        List<String> changes = new ArrayList<>();

        for (String field : oldContract.keySet()) {

            if (!newContract.containsKey(field)) {

                changes.add("Removed field: " + field);

            } else if (!oldContract.get(field)
                    .equals(newContract.get(field))) {

                changes.add(
                        "Changed field type: " + field
                                + " from " + oldContract.get(field)
                                + " to " + newContract.get(field)
                );
            }
        }

        boolean breaking = !changes.isEmpty();

        RiskAssessment risk =
                riskAssessmentService.assess(changes);

        return new ContractComparisonResponse(
                breaking,
                changes,
                risk
        );
    }
}