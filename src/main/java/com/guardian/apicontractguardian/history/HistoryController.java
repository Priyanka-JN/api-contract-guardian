package com.guardian.apicontractguardian.history;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/history")
public class HistoryController {

    private final AnalysisHistoryService analysisHistoryService;

    public HistoryController(
            AnalysisHistoryService analysisHistoryService) {

        this.analysisHistoryService = analysisHistoryService;
    }

    // GET /api/history
    @GetMapping
    public List<AnalysisHistory> getAllHistory() {

        return analysisHistoryService.getAllHistory();
    }

    // GET /api/history/statistics
    @GetMapping("/statistics")
    public HistoryStatistics getStatistics() {

        return analysisHistoryService.getStatistics();
    }

    // GET /api/history/api/{apiName}
    @GetMapping("/api/{apiName}")
    public List<AnalysisHistory> getHistoryByApiName(
            @PathVariable String apiName) {

        return analysisHistoryService.getHistoryByApiName(apiName);
    }

    // GET /api/history/risk/{riskLevel}
    @GetMapping("/risk/{riskLevel}")
    public List<AnalysisHistory> getHistoryByRiskLevel(
            @PathVariable String riskLevel) {

        return analysisHistoryService
                .getHistoryByRiskLevel(riskLevel);
    }

    // DELETE /api/history/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteHistoryById(
            @PathVariable long id) {

        boolean deleted =
                analysisHistoryService.deleteHistoryById(id);

        if (deleted) {
            return ResponseEntity.ok(
                    "History record with ID " + id +
                            " was deleted successfully."
            );
        }

        return ResponseEntity
                .notFound()
                .build();
    }
}