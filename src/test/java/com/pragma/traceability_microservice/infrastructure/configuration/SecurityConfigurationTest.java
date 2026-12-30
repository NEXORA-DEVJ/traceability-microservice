package com.pragma.traceability_microservice.infrastructure.configuration;

import com.pragma.traceability_microservice.domain.model.RoleName;
import com.pragma.traceability_microservice.infrastructure.output.feign.client.IFoodCourtFeignClient;
import com.pragma.traceability_microservice.infrastructure.output.feign.dto.RestaurantFeignResponseDto;
import com.pragma.traceability_microservice.infrastructure.output.mongo.repository.IOrderTraceRepository;
import com.pragma.traceability_microservice.infrastructure.security.SecurityConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.SecretKey;
import java.time.Instant;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigurationTest {

    private static final String TRACES_URL = "/api/v1/traces";
    private static final String ORDER_TRACES_URL = "/api/v1/traces/orders/{orderId}";
    private static final String RESTAURANT_EFFICIENCY_URL = "/api/v1/traces/restaurants/{restaurantId}/efficiency";
    private static final Long RESTAURANT_ID = 5L;
    private static final Long ORDER_ID = 30L;
    private static final Long USER_ID = 9L;
    private static final long ONE_HOUR_SECONDS = 3600L;
    private static final String TRACE_BODY = """
            {"orderId": 30, "clientId": 9, "restaurantId": 5, "previousStatus": "PENDING", "newStatus": "CANCELLED"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SecretKey jwtSigningKey;

    @MockitoBean
    private IOrderTraceRepository orderTraceRepository;

    @MockitoBean
    private IFoodCourtFeignClient foodCourtFeignClient;

    @Test
    void shouldReturnUnauthorizedWithoutToken() throws Exception {

        mockMvc.perform(get(ORDER_TRACES_URL, ORDER_ID))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(SecurityConstants.AUTHENTICATION_REQUIRED_MESSAGE));
    }

    @ParameterizedTest
    @EnumSource(value = RoleName.class, names = "CLIENT", mode = EnumSource.Mode.EXCLUDE)
    void shouldReturnForbiddenWhenReaderIsNotAClient(RoleName roleName) throws Exception {

        mockMvc.perform(get(ORDER_TRACES_URL, ORDER_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(roleName)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(SecurityConstants.ACCESS_DENIED_MESSAGE));
    }

    @Test
    void shouldLetClientReachTheTracesOfAnOrder() throws Exception {

        mockMvc.perform(get(ORDER_TRACES_URL, ORDER_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.CLIENT)))
                .andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @EnumSource(value = RoleName.class, names = {"CLIENT", "EMPLOYEE"})
    void shouldLetClientsAndEmployeesRegisterTraces(RoleName roleName) throws Exception {

        mockMvc.perform(post(TRACES_URL)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(roleName))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TRACE_BODY))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldReturnForbiddenWhenOwnerRegistersTrace() throws Exception {

        mockMvc.perform(post(TRACES_URL)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.OWNER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TRACE_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnUnauthorizedWhenReadingEfficiencyWithoutToken() throws Exception {

        mockMvc.perform(get(RESTAURANT_EFFICIENCY_URL, RESTAURANT_ID))
                .andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @EnumSource(value = RoleName.class, names = "OWNER", mode = EnumSource.Mode.EXCLUDE)
    void shouldReturnForbiddenWhenEfficiencyReaderIsNotAnOwner(RoleName roleName) throws Exception {

        mockMvc.perform(get(RESTAURANT_EFFICIENCY_URL, RESTAURANT_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(roleName)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(SecurityConstants.ACCESS_DENIED_MESSAGE));
    }

    @Test
    void shouldLetOwnerReadTheEfficiencyOfTheRestaurant() throws Exception {

        when(foodCourtFeignClient.findRestaurantById(RESTAURANT_ID)).thenReturn(new RestaurantFeignResponseDto(USER_ID));

        mockMvc.perform(get(RESTAURANT_EFFICIENCY_URL, RESTAURANT_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.OWNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders").isEmpty());
    }

    private String bearerTokenFor(RoleName roleName) {

        String token = Jwts.builder()
                .subject(String.valueOf(USER_ID))
                .claim(SecurityConstants.ROLE_CLAIM, roleName.name())
                .claim(Claims.EXPIRATION, Instant.now().plusSeconds(ONE_HOUR_SECONDS).getEpochSecond())
                .signWith(jwtSigningKey)
                .compact();
        return SecurityConstants.BEARER_PREFIX + token;
    }
}