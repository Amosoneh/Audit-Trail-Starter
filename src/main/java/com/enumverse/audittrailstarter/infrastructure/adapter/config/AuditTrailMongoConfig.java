package com.enumverse.audittrailstarter.infrastructure.adapter.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.mongodb.core.MongoTemplate;

/**
 * Auto-configuration for MongoDB-based audit trail support.
 * This configuration is activated when MongoDB is on the classpath.
 * Users should define their own repository extending AuditTrailMongoRepository
 * in their application.
 */
@AutoConfiguration
@ConditionalOnClass(MongoTemplate.class)
public class AuditTrailMongoConfig {

}
