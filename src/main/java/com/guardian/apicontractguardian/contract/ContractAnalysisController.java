package com.guardian.apicontractguardian.contract;

import com.guardian.apicontractguardian.consumer.Consumer;
import com.guardian.apicontractguardian.consumer.ConsumerService;
import com.guardian.apicontractguardian.history.AnalysisHistory;
import com.guardian.apicontractguardian.history.AnalysisHistoryService;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/contracts")
public class ContractAnalysisController {

    private final ConsumerService consumerService;
    private final SemanticAnalysisService semanticAnalysisService;
    private final AnalysisHistoryService analysisHistoryService;

    public ContractAnalysisController(
            ConsumerService consumerService,
            SemanticAnalysisService semanticAnalysisService,
            AnalysisHistoryService analysisHistoryService) {

        this.consumerService = consumerService;
        this.semanticAnalysisService = semanticAnalysisService;
        this.analysisHistoryService = analysisHistoryService;
    }

    @PostMapping("/analyze")
    public Map<String, Object> analyze(
            @RequestBody ContractRequest request) {

        Map<String, String> oldContract = request.oldContract();
        Map<String, String> newContract = request.newContract();

        List<String> changes = new ArrayList<>();

        // 1. Detect removed fields
        for (String field : oldContract.keySet()) {

            if (!newContract.containsKey(field)) {

                changes.add(
                        "Field '" + field + "' was removed"
                );
            }
        }

        // 2. Detect added fields
        for (String field : newContract.keySet()) {

            if (!oldContract.containsKey(field)) {

                changes.add(
                        "Field '" + field + "' was added"
                );
            }
        }

        // 3. Detect actual data type changes
        for (String field : oldContract.keySet()) {

            if (newContract.containsKey(field)) {

                String oldType = oldContract.get(field);
                String newType = newContract.get(field);

                if (!oldType.equalsIgnoreCase(newType)) {

                    if (isDataType(oldType) && isDataType(newType)) {

                        changes.add(
                                "Field '" + field
                                        + "' changed type from "
                                        + oldType
                                        + " to "
                                        + newType
                        );
                    }
                }
            }
        }

        // 4. Semantic analysis
        List<String> semanticChanges =
                semanticAnalysisService.detectSemanticChanges(
                        oldContract,
                        newContract
                );

        // 5. Determine breaking change
        boolean breaking = false;

        for (String change : changes) {

            if (change.contains("was removed")
                    || change.contains("changed type")) {

                breaking = true;
                break;
            }
        }

        // Semantic changes can also be breaking
        if (!semanticChanges.isEmpty()) {
            breaking = true;
        }

        // 6. Find affected consumers
        List<Consumer> affectedConsumers =
                consumerService.getConsumersByApiName(
                        request.apiName()
                );

        // 7. Calculate risk score
        int riskScore = 0;

        if (breaking) {
            riskScore += 40;
        }

        for (Consumer consumer : affectedConsumers) {

            if ("CRITICAL".equalsIgnoreCase(
                    consumer.getCriticality())) {

                riskScore += 40;

            } else if ("HIGH".equalsIgnoreCase(
                    consumer.getCriticality())) {

                riskScore += 30;

            } else if ("MEDIUM".equalsIgnoreCase(
                    consumer.getCriticality())) {

                riskScore += 20;

            } else {

                riskScore += 10;
            }
        }

        // 8. Determine risk level
        String riskLevel;

        if (riskScore >= 70) {

            riskLevel = "HIGH";

        } else if (riskScore >= 40) {

            riskLevel = "MEDIUM";

        } else {

            riskLevel = "LOW";
        }

        // 9. Generate explanation
        String explanation =
        "Risk analysis for " + request.apiName() + ": "
                + changes.size()
                + " structural change(s), "
                + semanticChanges.size()
                + " semantic change(s), and "
                + affectedConsumers.size()
                + " affected consumer(s). ";

if (breaking) {
    explanation += "The change is breaking. ";
} else {
    explanation += "No breaking change was detected. ";
}

if (!affectedConsumers.isEmpty()) {
    explanation += "Affected consumers include: ";

    for (Consumer consumer : affectedConsumers) {
        explanation += consumer.getName()
                + " ("
                + consumer.getCriticality()
                + "), ";
    }
}

explanation += "Risk score: "
        + riskScore
        + ". Final risk level: "
        + riskLevel
        + ".";

        // 10. Save the analysis so it appears in the history screen
        AnalysisHistory saved = analysisHistoryService.saveAnalysis(
                request.apiName(),
                breaking,
                changes,
                semanticChanges,
                riskScore,
                riskLevel
        );

        // 11. Return analysis result
        return Map.of(
                "historyId", saved.getId(),
                "apiName", request.apiName(),
                "breaking", breaking,
                "changes", changes,
                "semanticChanges", semanticChanges,
                "affectedConsumers", affectedConsumers,
                "riskScore", riskScore,
                "riskLevel", riskLevel,
                "explanation", explanation
        );
    }

    // Check whether a value represents a data type
    private boolean isDataType(String value) {

        return value.equalsIgnoreCase("string")
                || value.equalsIgnoreCase("integer")
                || value.equalsIgnoreCase("long")
                || value.equalsIgnoreCase("double")
                || value.equalsIgnoreCase("float")
                || value.equalsIgnoreCase("boolean")
                || value.equalsIgnoreCase("number")
                || value.equalsIgnoreCase("object")
                || value.equalsIgnoreCase("array");
    }

    // Request model
    public record ContractRequest(
            String apiName,
            Map<String, String> oldContract,
            Map<String, String> newContract
    ) {
    }
}