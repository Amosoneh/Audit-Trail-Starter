package com.enumverse.audittrailstarter.infrastructure.adapter.config;

import jakarta.persistence.EntityManager;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;

/**
 * Auto-configuration for JPA-based audit trail support.
 * This configuration is activated when JPA is on the classpath.
 * Users should define their own repository extending AuditTrailJpaRepository in
 * their application.
 */
@AutoConfiguration
@ConditionalOnClass(EntityManager.class)
public class AuditTrailJpaConfig {
}
