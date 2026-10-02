package com.guardian.apicontractguardian.risk;

import com.guardian.apicontractguardian.consumer.Consumer;
import com.guardian.apicontractguardian.consumer.ConsumerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/risk")
public class RiskAnalysisController {

    private final ConsumerService consumerService;

    public RiskAnalysisController(ConsumerService consumerService) {
        this.consumerService = consumerService;
    }

    @PostMapping("/analyze")
    public Map<String, Object> analyzeRisk(
            @RequestBody RiskRequest request) {

        List<Consumer> affectedConsumers =
                consumerService.getConsumersByApiName(request.apiName());

        boolean breaking = false;

        for (String change : request.changes()) {
            if (change.toLowerCase().contains("removed")
                    || change.toLowerCase().contains("changed")) {
                breaking = true;
                break;
            }
        }

        int score = 0;

        if (breaking) {
            score += 40;
        }

        for (Consumer consumer : affectedConsumers) {

            if ("CRITICAL".equalsIgnoreCase(consumer.getCriticality())) {
                score += 40;
            } else if ("HIGH".equalsIgnoreCase(consumer.getCriticality())) {
                score += 30;
            } else if ("MEDIUM".equalsIgnoreCase(consumer.getCriticality())) {
                score += 20;
            } else {
                score += 10;
            }
        }

        String level;

        if (score >= 70) {
            level = "HIGH";
        } else if (score >= 40) {
            level = "MEDIUM";
        } else {
            level = "LOW";
        }

        String explanation =
                "The API change was analyzed against its affected consumers. "
                + affectedConsumers.size()
                + " consumer(s) depend on this API. "
                + "Breaking change: " + breaking
                + ". Final risk level: " + level + ".";

        return Map.of(
                "apiName", request.apiName(),
                "breaking", breaking,
                "changes", request.changes(),
                "affectedConsumers", affectedConsumers,
                "riskScore", score,
                "riskLevel", level,
                "explanation", explanation
        );
    }

    public record RiskRequest(
            String apiName,
            List<String> changes
    ) {
    }
}