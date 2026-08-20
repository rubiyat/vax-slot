package com.vaxslot.audit;

import com.vaxslot.common.CorrelationIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final AuditLogRepository auditLogRepository;

    @AfterReturning(pointcut = "@annotation(auditable)", returning = "result")
    public void logAudit(JoinPoint joinPoint, Auditable auditable, Object result) {
        try {
            String userEmail = "ANONYMOUS";
            Long userId = null;

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                userEmail = auth.getName();
            }

            String ipAddress = "UNKNOWN";
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                ipAddress = request.getRemoteAddr();
            }

            String correlationId = MDC.get(CorrelationIdFilter.CORRELATION_ID_LOG_VAR);

            AuditLog logEntry = AuditLog.builder()
                    .userId(userId)
                    .userEmail(userEmail)
                    .action(auditable.action())
                    .entityName(auditable.entity())
                    .newValues(result != null ? result.toString() : null)
                    .ipAddress(ipAddress)
                    .correlationId(correlationId)
                    .createdAt(LocalDateTime.now())
                    .build();

            auditLogRepository.save(logEntry);
            log.info("Audit log saved: action={}, entity={}, user={}", auditable.action(), auditable.entity(), userEmail);
        } catch (Exception e) {
            log.error("Failed to save audit log", e);
        }
    }
}
