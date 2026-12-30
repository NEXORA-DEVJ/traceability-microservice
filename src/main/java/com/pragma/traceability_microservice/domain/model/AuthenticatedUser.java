package com.pragma.traceability_microservice.domain.model;

public record AuthenticatedUser(Long id, RoleName role) {

    public boolean hasRole(RoleName expectedRole) {
        return role == expectedRole;
    }
}