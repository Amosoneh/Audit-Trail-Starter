package com.enumverse.audittrailstarter.infrastructure.adapter.config;

import com.enumverse.audittrailstarter.application.port.input.AuditTrailEntityFactory;
import com.enumverse.audittrailstarter.domain.service.AuditTrailService;
import com.enumverse.audittrailstarter.domain.service.aspect.AuditTrailAspect;
import com.enumverse.audittrailstarter.infrastructure.adapter.output.persistence.repository.AuditTrailRepository;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@AutoConfiguration
@EnableAspectJAutoProxy
public class AuditTrailConfig {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBean({ AuditTrailRepository.class, AuditTrailEntityFactory.class })
    public <T, ID> AuditTrailService<T, ID> auditTrailService(AuditTrailRepository<T, ID> repository) {
        return new AuditTrailService<>(repository);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBean({ AuditTrailService.class, AuditTrailEntityFactory.class })
    public <T, ID> AuditTrailAspect<T, ID> auditTrailAspect(AuditTrailService<T, ID> service,
            AuditTrailEntityFactory<T> factory) {
        return new AuditTrailAspect<>(service, factory);
    }
}
