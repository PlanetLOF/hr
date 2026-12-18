package com.acme.hr.shared.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Development/test security: HTTP Basic with in-memory users.
 * Real deployments use {@link OidcSecurityConfig}.
 *
 * <p>Users: {@code admin/admin} (all roles), {@code manager/manager}, {@code employee/employee}.
 */
@Configuration
@Profile({"dev", "test"})
public class DevSecurityConfig {

    @Bean
    SecurityFilterChain devFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health/**", "/actuator/info", "/error").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs",
                                "/v3/api-docs/**").permitAll()
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService devUsers(PasswordEncoder encoder) {
        UserDetails admin = User.withUsername("admin")
                .password(encoder.encode("admin"))
                .roles(Roles.HR_ADMIN, Roles.PAYROLL_ADMIN, Roles.MANAGER, Roles.RECRUITER, Roles.EMPLOYEE)
                .build();
        UserDetails manager = User.withUsername("manager")
                .password(encoder.encode("manager"))
                .roles(Roles.MANAGER, Roles.EMPLOYEE)
                .build();
        UserDetails employee = User.withUsername("employee")
                .password(encoder.encode("employee"))
                .roles(Roles.EMPLOYEE)
                .build();
        return new InMemoryUserDetailsManager(admin, manager, employee);
    }
}
