package com.enumverse.audittrailstarter.infrastructure.adapter.output.persistence.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface AuditTrailRepository<T, ID> extends CrudRepository<T, ID> {
}
