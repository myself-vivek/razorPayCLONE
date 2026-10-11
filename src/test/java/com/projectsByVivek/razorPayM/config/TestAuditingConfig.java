package com.projectsByVivek.razorPayM.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

@TestConfiguration(proxyBeanMethods = false)
public class TestAuditingConfig {
    @Bean("auditorAwareImpl")
    AuditorAware<String> testAuditorAware(){
        return () -> Optional.of("SYSTEM");
    }
}
