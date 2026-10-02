package com.guardian.apicontractguardian.risk;

import com.guardian.apicontractguardian.consumer.Consumer;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RiskAnalysisService {

    public int calculateRiskScore(
            boolean breaking,
            List<String> changes,
            List<String> semanticChanges,
            List<Consumer> affectedConsumers) {

        int score = 0;

        // Breaking change risk
        if (breaking) {
            score += 30;
        }

        // Structural change risk
        for (String change : changes) {

            if (change.contains("was removed")) {
                score += 25;

            } else if (change.contains("changed type")) {
                score += 20;

            } else if (change.contains("was added")) {
                score += 5;
            }
        }

        // Semantic change risk
        for (String semanticChange : semanticChanges) {
            score += 20;
        }

        // Consumer criticality risk
        for (Consumer consumer : affectedConsumers) {

            String criticality = consumer.getCriticality();

            if ("CRITICAL".equalsIgnoreCase(criticality)) {
                score += 30;

            } else if ("HIGH".equalsIgnoreCase(criticality)) {
                score += 20;

            } else if ("MEDIUM".equalsIgnoreCase(criticality)) {
                score += 10;

            } else if ("LOW".equalsIgnoreCase(criticality)) {
                score += 5;
            }
        }

        // Maximum risk score = 100
        return Math.min(score, 100);
    }

    public String determineRiskLevel(int score) {

        if (score >= 70) {
            return "HIGH";

        } else if (score >= 40) {
            return "MEDIUM";

        } else {
            return "LOW";
        }
    }
}