package com.guardian.apicontractguardian.impact;

import com.guardian.apicontractguardian.consumer.Consumer;
import com.guardian.apicontractguardian.consumer.ConsumerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/impact")
public class ImpactAnalysisController {

    private final ConsumerService consumerService;

    public ImpactAnalysisController(ConsumerService consumerService) {
        this.consumerService = consumerService;
    }

    @GetMapping("/{apiName}")
    public List<Consumer> getAffectedConsumers(@PathVariable String apiName) {
        return consumerService.getConsumersByApiName(apiName);
    }
}