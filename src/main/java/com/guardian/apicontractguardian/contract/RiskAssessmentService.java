package com.guardian.apicontractguardian.contract;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RiskAssessmentService {

    public RiskAssessment assess(List<String> changes) {

        if (changes == null || changes.isEmpty()) {
            return new RiskAssessment(
                    0,
                    "LOW",
                    "No breaking changes detected."
            );
        }

        int score = 0;

        for (String change : changes) {

            if (change.startsWith("Removed field:")) {
                score += 50;
            }

            if (change.startsWith("Changed field type:")) {
                score += 40;
            }
        }

        if (score > 100) {
            score = 100;
        }

        String level;

        if (score >= 80) {
            level = "HIGH";
        } else if (score >= 50) {
            level = "MEDIUM";
        } else {
            level = "LOW";
        }

        String reason =
                "Risk calculated from detected API contract changes.";

        return new RiskAssessment(score, level, reason);
    }
}