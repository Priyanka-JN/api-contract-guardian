package com.guardian.apicontractguardian.history;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalysisHistoryService {

    private final AnalysisHistoryRepository repository;

    public AnalysisHistoryService(AnalysisHistoryRepository repository) {
        this.repository = repository;
    }

    // Save an existing AnalysisHistory object
    public AnalysisHistory save(AnalysisHistory history) {
        return repository.save(history);
    }

    // Save analysis result
    public AnalysisHistory saveAnalysis(
            String apiName,
            boolean breaking,
            List<String> changes,
            List<String> semanticChanges,
            int riskScore,
            String riskLevel
    ) {

        AnalysisHistory history = new AnalysisHistory(
                apiName,
                breaking,
                changes,
                semanticChanges,
                riskScore,
                riskLevel
        );

        return repository.save(history);
    }

    // Get all analysis history
    public List<AnalysisHistory> getAllHistory() {
        return repository.findAll();
    }

    // Get history by API name
    public List<AnalysisHistory> getHistoryByApiName(String apiName) {
        return repository.findByApiName(apiName);
    }

    // Get history by risk level
    public List<AnalysisHistory> getHistoryByRiskLevel(String riskLevel) {
        return repository.findByRiskLevel(riskLevel);
    }

    // Delete history by ID
    public void deleteHistory(Long id) {
        repository.deleteById(id);
    }

    // Delete history by ID and return true/false
    // This method is used by HistoryController
    public boolean deleteHistoryById(long id) {

        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }

        return false;
    }

    // Get history statistics
    public HistoryStatistics getStatistics() {

        List<AnalysisHistory> allHistory = repository.findAll();

        long totalAnalyses = allHistory.size();

        long breakingAnalyses = allHistory.stream()
                .filter(AnalysisHistory::isBreaking)
                .count();

        long highRiskAnalyses = allHistory.stream()
                .filter(history ->
                        "HIGH".equalsIgnoreCase(history.getRiskLevel()))
                .count();

        long mediumRiskAnalyses = allHistory.stream()
                .filter(history ->
                        "MEDIUM".equalsIgnoreCase(history.getRiskLevel()))
                .count();

        long lowRiskAnalyses = allHistory.stream()
                .filter(history ->
                        "LOW".equalsIgnoreCase(history.getRiskLevel()))
                .count();

        return new HistoryStatistics(
                totalAnalyses,
                breakingAnalyses,
                highRiskAnalyses,
                mediumRiskAnalyses,
                lowRiskAnalyses
        );
    }
}