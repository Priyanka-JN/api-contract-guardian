package com.guardian.apicontractguardian.history;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class AnalysisHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String apiName;

    private boolean breaking;

    @ElementCollection
    private List<String> changes = new ArrayList<>();

    @ElementCollection
    private List<String> semanticChanges = new ArrayList<>();

    private int riskScore;

    private String riskLevel;

    private LocalDateTime analyzedAt;

    public AnalysisHistory() {
    }

    public AnalysisHistory(
            String apiName,
            boolean breaking,
            List<String> changes,
            List<String> semanticChanges,
            int riskScore,
            String riskLevel
    ) {
        this.apiName = apiName;
        this.breaking = breaking;
        this.changes = changes;
        this.semanticChanges = semanticChanges;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.analyzedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getApiName() {
        return apiName;
    }

    public void setApiName(String apiName) {
        this.apiName = apiName;
    }

    public boolean isBreaking() {
        return breaking;
    }

    public void setBreaking(boolean breaking) {
        this.breaking = breaking;
    }

    public List<String> getChanges() {
        return changes;
    }

    public void setChanges(List<String> changes) {
        this.changes = changes;
    }

    public List<String> getSemanticChanges() {
        return semanticChanges;
    }

    public void setSemanticChanges(List<String> semanticChanges) {
        this.semanticChanges = semanticChanges;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public LocalDateTime getAnalyzedAt() {
        return analyzedAt;
    }

    public void setAnalyzedAt(LocalDateTime analyzedAt) {
        this.analyzedAt = analyzedAt;
    }
}