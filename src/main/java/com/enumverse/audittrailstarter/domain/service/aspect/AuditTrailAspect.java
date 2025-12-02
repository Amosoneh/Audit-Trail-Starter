package com.enumverse.audittrailstarter.domain.service.aspect;

import com.enumverse.audittrailstarter.application.annotation.Auditable;
import com.enumverse.audittrailstarter.application.port.input.AuditTrailEntityFactory;
import com.enumverse.audittrailstarter.domain.service.AuditTrailService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

@Aspect
@RequiredArgsConstructor
public class AuditTrailAspect<T, ID> {

    private final AuditTrailService<T, ID> service;
    private final AuditTrailEntityFactory<T> factory;

    private final ExpressionParser parser = new SpelExpressionParser();

    private final DefaultParameterNameDiscoverer paramNameDiscoverer = new DefaultParameterNameDiscoverer();

    @Before("@annotation(auditable)")
    public void logAudit(JoinPoint joinPoint, Auditable auditable) {
        handleAudit(joinPoint, auditable, "ATTEMPTED", null, null);
    }
    @AfterReturning(value = "@annotation(auditable)", returning = "result")
    public void logAudit(JoinPoint joinPoint, Auditable auditable, Object result) {
        handleAudit(joinPoint, auditable, "SUCCESS", result, null);
    }
    @AfterThrowing(value = "@annotation(auditable)", throwing = "ex")
    public void logAudit(JoinPoint joinPoint, Auditable auditable, Exception ex) {
        handleAudit(joinPoint, auditable, "FAILED", null, ex);
    }

    private void handleAudit(JoinPoint joinPoint, Auditable auditable, String status, Object result, Exception ex) {
        String methodSignature = joinPoint.getSignature().toShortString();
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        Object[] args = joinPoint.getArgs();

        // Create SpEL context with method params
        EvaluationContext context = getEvaluationContext(result, ex, method, args);

        Map<String, Object> extractedContext = getExtractedContext(auditable, context);

        // Create the audit entity
        T entity = factory.create(result, args, methodSignature, extractedContext, status, auditable.action());

        // Save via repository
        service.log(entity);
    }

    private Map<String, Object> getExtractedContext(Auditable auditable, EvaluationContext context) {
        Map<String, Object> extractedContext = new HashMap<>();
        for (String ctx : auditable.expressions()) {
            String[] parts = ctx.split("=", 2);
            if (parts.length == 2) {
                String key = parts[0].trim();
                Expression expression = parser.parseExpression(parts[1].trim());
                Object value = expression.getValue(context);
                extractedContext.put(key, value);
            }
        }
        return extractedContext;
    }

    private EvaluationContext getEvaluationContext(Object result, Exception ex, Method method, Object[] args) {
        EvaluationContext context = new StandardEvaluationContext();
        String[] paramNames = paramNameDiscoverer.getParameterNames(method);
        if (paramNames != null) {
            for (int i = 0; i < paramNames.length; i++) {
                context.setVariable(paramNames[i], args[i]);
            }
        }
        context.setVariable("result", result);
        context.setVariable("error", ex);
        return context;
    }
}
