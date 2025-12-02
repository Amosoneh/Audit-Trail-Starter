package com.enumverse.audittrailstarter.domain.service;

import com.enumverse.audittrailstarter.infrastructure.adapter.output.persistence.repository.AuditTrailRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AuditTrailService<T, ID>{
    private final AuditTrailRepository<T, ID> repository;
    public void log(T entity) {
        repository.save(entity);
    }

}
