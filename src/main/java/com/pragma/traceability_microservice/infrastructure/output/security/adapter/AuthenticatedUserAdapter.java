package com.pragma.traceability_microservice.infrastructure.output.security.adapter;

import com.pragma.traceability_microservice.domain.model.AuthenticatedUser;
import com.pragma.traceability_microservice.domain.model.RoleName;
import com.pragma.traceability_microservice.domain.spi.IAuthenticatedUserPort;
import com.pragma.traceability_microservice.infrastructure.security.SecurityConstants;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class AuthenticatedUserAdapter implements IAuthenticatedUserPort {

    @Override
    public AuthenticatedUser getAuthenticatedUser() {

        Authentication authentication =
                Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication());

        return new AuthenticatedUser((Long) authentication.getPrincipal(), findRole(authentication));
    }

    private RoleName findRole(Authentication authentication) {

        String authority = authentication.getAuthorities().iterator().next().getAuthority();

        return RoleName.valueOf(Objects.requireNonNull(authority).substring(SecurityConstants.ROLE_PREFIX.length()));
    }
}