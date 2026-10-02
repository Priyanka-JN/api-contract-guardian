package com.guardian.apicontractguardian.contract;

public class RiskAssessment {

    private int score;
    private String level;
    private String reason;

    public RiskAssessment(int score, String level, String reason) {
        this.score = score;
        this.level = level;
        this.reason = reason;
    }

    public int getScore() {
        return score;
    }

    public String getLevel() {
        return level;
    }

    public String getReason() {
        return reason;
    }
}