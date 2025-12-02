package com.enumverse.audittrailstarter.infrastructure.adapter.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@ConditionalOnClass(MongoTemplate.class)
@EnableMongoRepositories(basePackages = "com.enumverse.audittrailstarter.infrastructure.adapter.output.persistence.repository")
public class AuditTrailMongoConfig {

}
