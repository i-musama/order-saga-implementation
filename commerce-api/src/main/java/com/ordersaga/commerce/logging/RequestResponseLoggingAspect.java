package com.ordersaga.commerce.logging;

import java.util.Arrays;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;

@Aspect
@Component
public class RequestResponseLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(RequestResponseLoggingAspect.class);

    @Around("@within(restController)")
    public Object logRequestResponse(ProceedingJoinPoint joinPoint, RestController restController) throws Throwable {
        String traceId = java.util.UUID.randomUUID().toString();
        MDC.put("traceId", traceId);
        long start = System.currentTimeMillis();
        Object[] sanitizedArgs =
                Arrays.stream(joinPoint.getArgs()).map(SensitiveDataSanitizer::sanitize).toArray();
        log.info(
                "REST {}.{} args={}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                sanitizedArgs);
        try {
            Object response = joinPoint.proceed();
            log.info(
                    "REST {}.{} completed in {}ms response={}",
                    joinPoint.getSignature().getDeclaringTypeName(),
                    joinPoint.getSignature().getName(),
                    System.currentTimeMillis() - start,
                    SensitiveDataSanitizer.sanitize(response));
            return response;
        } finally {
            MDC.remove("traceId");
        }
    }
}
