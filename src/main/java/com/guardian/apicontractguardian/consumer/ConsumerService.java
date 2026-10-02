package com.guardian.apicontractguardian.consumer;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConsumerService {

    private final ConsumerRepository consumerRepository;

    public ConsumerService(ConsumerRepository consumerRepository) {
        this.consumerRepository = consumerRepository;
    }

    public List<Consumer> getAllConsumers() {
        return consumerRepository.findAll();
    }

    public Consumer addConsumer(Consumer consumer) {
        return consumerRepository.save(consumer);
    }

    public List<Consumer> getConsumersByApiName(String apiName) {
        return consumerRepository.findByApiNameIgnoreCase(apiName);
    }
}