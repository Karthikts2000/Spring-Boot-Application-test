package com.ems.auth.entity;

/**
 * Roles supported by the EMS platform. Persisted as STRING in the database
 * and mapped to Spring Security authorities as {@code ROLE_<name>}.
 */
public enum Role {
    ADMIN,
    HR,
    EMPLOYEE
}
