package com.guardian.apicontractguardian;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(
        basePackages = "com.guardian.apicontractguardian"
)
public class ApiContractGuardianApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                ApiContractGuardianApplication.class,
                args
        );
    }
}