package com.enumverse.audittrailstarter.infrastructure.adapter.output.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface AuditTrailJpaRepository<T, ID> extends JpaRepository<T, ID>, AuditTrailRepository<T, ID> {
}
