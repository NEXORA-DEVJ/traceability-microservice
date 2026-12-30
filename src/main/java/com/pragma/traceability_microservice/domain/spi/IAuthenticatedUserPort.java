package com.pragma.traceability_microservice.domain.spi;

import com.pragma.traceability_microservice.domain.model.AuthenticatedUser;

public interface IAuthenticatedUserPort {

    AuthenticatedUser getAuthenticatedUser();
}