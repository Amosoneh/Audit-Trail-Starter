package com.enumverse.audittrailstarter.infrastructure.adapter.output.persistence.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface AuditTrailMongoRepository<T, ID> extends MongoRepository<T, ID>, AuditTrailRepository<T, ID> {
}
