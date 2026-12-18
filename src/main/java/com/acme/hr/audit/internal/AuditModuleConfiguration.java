package com.acme.hr.audit.internal;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * Registers the audit filter after the security filter chain (which runs
 * at order -100), so the authenticated principal is available.
 */
@Configuration
class AuditModuleConfiguration {

    @Bean
    FilterRegistrationBean<AuditFilter> auditFilterRegistration(AuditRecorder recorder) {
        FilterRegistrationBean<AuditFilter> registration =
                new FilterRegistrationBean<>(new AuditFilter(recorder));
        registration.addUrlPatterns("/api/*");
        registration.setOrder(Ordered.LOWEST_PRECEDENCE);
        return registration;
    }
}
