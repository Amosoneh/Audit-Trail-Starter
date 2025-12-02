package com.enumverse.audittrailstarter.infrastructure.adapter.config;

import jakarta.persistence.EntityManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@ConditionalOnClass(EntityManager.class)
@EnableJpaRepositories(basePackages = "com.enumverse.audittrailstarter.infrastructure.adapter.output.persistence.repository")
public class AuditTrailJpaConfig {
}
