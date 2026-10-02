package com.guardian.apicontractguardian.consumer;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consumers")
public class ConsumerController {

    private final ConsumerService consumerService;

    public ConsumerController(ConsumerService consumerService) {
        this.consumerService = consumerService;
    }

    @GetMapping
    public List<Consumer> getAllConsumers() {
        return consumerService.getAllConsumers();
    }

    @PostMapping
    public Consumer addConsumer(@RequestBody Consumer consumer) {
        return consumerService.addConsumer(consumer);
    }
}