package com.enumverse.audittrailstarter.application.port.input;

import java.util.Map;

@FunctionalInterface
public interface AuditTrailEntityFactory<T> {
    T create(Object returnValue, Object[] methodArgs, String methodSignature, Map<String, Object> extractedValues, String status, String action);
}
