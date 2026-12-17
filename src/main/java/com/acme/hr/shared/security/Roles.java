package com.acme.hr.shared.security;

/**
 * Application roles. Authorities are stored with the standard
 * {@code ROLE_} prefix, so {@code hasRole('HR_ADMIN')} matches
 * {@code ROLE_HR_ADMIN}.
 */
public final class Roles {

    public static final String EMPLOYEE = "EMPLOYEE";
    public static final String MANAGER = "MANAGER";
    public static final String HR_ADMIN = "HR_ADMIN";
    public static final String PAYROLL_ADMIN = "PAYROLL_ADMIN";
    public static final String RECRUITER = "RECRUITER";

    private Roles() {
    }
}
