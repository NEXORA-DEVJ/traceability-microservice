package com.pragma.traceability_microservice.infrastructure.output.security.adapter;

import com.pragma.traceability_microservice.domain.model.AuthenticatedUser;
import com.pragma.traceability_microservice.domain.model.RoleName;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthenticatedUserAdapterTest {

    private static final Long USER_ID = 7L;

    private final AuthenticatedUserAdapter authenticatedUserAdapter = new AuthenticatedUserAdapter();

    @AfterEach
    void clearSecurityContext() {

        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReturnIdAndRoleFromSecurityContext() {

        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                USER_ID, null, List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE"))));

        assertEquals(new AuthenticatedUser(USER_ID, RoleName.EMPLOYEE), authenticatedUserAdapter.getAuthenticatedUser());
    }
}