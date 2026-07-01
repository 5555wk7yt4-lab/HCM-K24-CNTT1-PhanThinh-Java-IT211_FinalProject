package com.courtbooking.aspect;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.stream.Collectors;

@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Before("execution(* com.courtbooking.controller..*(..))")
    public void logRequest(JoinPoint joinPoint) {
        HttpServletRequest request = getCurrentRequest();
        String args = Arrays.stream(joinPoint.getArgs())
                .map(arg -> arg == null ? "null" : arg.getClass().getSimpleName())
                .collect(Collectors.joining(", "));

        log.info("[REQUEST] {} {} -> {}({})",
                request != null ? request.getMethod() : "UNKNOWN",
                request != null ? request.getRequestURI() : "UNKNOWN",
                joinPoint.getSignature().getName(),
                args);
    }

    @AfterReturning(pointcut = "execution(* com.courtbooking.controller..*(..))", returning = "result")
    public void logResponse(JoinPoint joinPoint, Object result) {
        HttpServletRequest request = getCurrentRequest();
        log.info("[RESPONSE] {} {} -> {} completed",
                request != null ? request.getMethod() : "UNKNOWN",
                request != null ? request.getRequestURI() : "UNKNOWN",
                joinPoint.getSignature().getName());

        if (isBookingEndpoint(request) && result instanceof ResponseEntity<?> responseEntity) {
            if (responseEntity.getStatusCode().is2xxSuccessful()) {
                log.info("[BOOKING SUCCESS] {} {}", request.getMethod(), request.getRequestURI());
            }
        }
    }

    @AfterThrowing(pointcut = "execution(* com.courtbooking.controller..*(..))", throwing = "exception")
    public void logException(JoinPoint joinPoint, Throwable exception) {
        HttpServletRequest request = getCurrentRequest();
        log.error("[EXCEPTION] {} {} -> {} failed: {}",
                request != null ? request.getMethod() : "UNKNOWN",
                request != null ? request.getRequestURI() : "UNKNOWN",
                joinPoint.getSignature().getName(),
                exception.getMessage());

        if (isBookingEndpoint(request)) {
            log.warn("[BOOKING FAILED] {} {} - {}",
                    request.getMethod(), request.getRequestURI(), exception.getMessage());
        }
    }

    private boolean isBookingEndpoint(HttpServletRequest request) {
        return request != null && request.getRequestURI() != null
                && request.getRequestURI().contains("/bookings");
    }

    private HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }
}
