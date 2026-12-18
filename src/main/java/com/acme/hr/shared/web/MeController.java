package com.acme.hr.shared.web;

import com.acme.hr.shared.security.CurrentEmployeeAccess;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Identity of the authenticated caller: principal name, granted roles and
 * the employee record it is linked to (if any).
 */
@RestController
@RequestMapping("/api/v1/me")
public class MeController {

    private final CurrentEmployeeAccess access;

    public MeController(CurrentEmployeeAccess access) {
        this.access = access;
    }

    public record MeView(String username, List<String> roles, UUID employeeId) {
    }

    @GetMapping
    public MeView me(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        UUID employeeId = access.currentEmployeeId(authentication).orElse(null);
        return new MeView(authentication.getName(), roles, employeeId);
    }
}
