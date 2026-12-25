package com.hydrogen.core.system.aspect;

import com.hydrogen.core.system.annotation.OperationAudit;
import com.hydrogen.core.system.service.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@RequiredArgsConstructor
public class OperationAuditAspect {

    private static final ExpressionParser EXPRESSION_PARSER = new SpelExpressionParser();
    private static final DefaultParameterNameDiscoverer PARAMETER_NAME_DISCOVERER =
            new DefaultParameterNameDiscoverer();

    private final AuditService auditService;

    @Around("@annotation(operationAudit)")
    public Object audit(ProceedingJoinPoint joinPoint, OperationAudit operationAudit) throws Throwable {
        long start = System.nanoTime();
        String result = "SUCCESS";
        String errorMessage = null;
        try {
            return joinPoint.proceed();
        } catch (Throwable throwable) {
            result = "FAILED";
            errorMessage = throwable.getMessage();
            throw throwable;
        } finally {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                long durationMs = (System.nanoTime() - start) / 1_000_000;
                auditService.recordOperation(
                        operationAudit.module(),
                        operationAudit.action(),
                        emptyToNull(operationAudit.resourceType()),
                        resolveResourceId(joinPoint, operationAudit.resourceId()),
                        result,
                        errorMessage,
                        durationMs,
                        request
                );
            }
        }
    }

    private String resolveResourceId(ProceedingJoinPoint joinPoint, String expression) {
        if (expression == null || expression.isBlank()) {
            return null;
        }
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] parameterNames = PARAMETER_NAME_DISCOVERER.getParameterNames(signature.getMethod());
        StandardEvaluationContext context = new StandardEvaluationContext();
        if (parameterNames != null) {
            Object[] args = joinPoint.getArgs();
            for (int index = 0; index < parameterNames.length; index++) {
                context.setVariable(parameterNames[index], args[index]);
            }
        }
        try {
            Object value = EXPRESSION_PARSER.parseExpression(expression).getValue(context);
            return value == null ? null : value.toString();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
