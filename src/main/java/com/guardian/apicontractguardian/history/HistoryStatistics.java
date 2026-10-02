package com.guardian.apicontractguardian.history;

public class HistoryStatistics {

    private final long totalAnalyses;
    private final long breakingAnalyses;
    private final long highRiskAnalyses;
    private final long mediumRiskAnalyses;
    private final long lowRiskAnalyses;

    public HistoryStatistics(
            long totalAnalyses,
            long breakingAnalyses,
            long highRiskAnalyses,
            long mediumRiskAnalyses,
            long lowRiskAnalyses) {

        this.totalAnalyses = totalAnalyses;
        this.breakingAnalyses = breakingAnalyses;
        this.highRiskAnalyses = highRiskAnalyses;
        this.mediumRiskAnalyses = mediumRiskAnalyses;
        this.lowRiskAnalyses = lowRiskAnalyses;
    }

    public long getTotalAnalyses() {
        return totalAnalyses;
    }

    public long getBreakingAnalyses() {
        return breakingAnalyses;
    }

    public long getHighRiskAnalyses() {
        return highRiskAnalyses;
    }

    public long getMediumRiskAnalyses() {
        return mediumRiskAnalyses;
    }

    public long getLowRiskAnalyses() {
        return lowRiskAnalyses;
    }
}