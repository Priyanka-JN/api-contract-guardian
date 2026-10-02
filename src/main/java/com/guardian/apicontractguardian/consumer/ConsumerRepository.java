package com.guardian.apicontractguardian.consumer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsumerRepository extends JpaRepository<Consumer, Long> {

    List<Consumer> findByApiNameIgnoreCase(String apiName);
}