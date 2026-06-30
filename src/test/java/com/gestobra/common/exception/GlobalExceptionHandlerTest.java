package com.gestobra.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldReturnBadRequestForBusinessRuleExceptions() {
        var response = handler.handleBusinessRule(new BusinessRuleException("Invalid business action"), request("/api/v1/projects"));

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("Invalid business action");
        assertThat(response.getBody().path()).isEqualTo("/api/v1/projects");
    }

    @Test
    void shouldReturnUnauthorizedForInvalidCredentials() {
        var response = handler.handleBadCredentials(new BadCredentialsException("bad"), request("/api/v1/auth/login"));

        assertThat(response.getStatusCode().value()).isEqualTo(401);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("Invalid credentials");
    }

    @Test
    void shouldReturnForbiddenForAccessDenied() {
        var response = handler.handleAccessDenied(new AccessDeniedException("denied"), request("/api/v1/users"));

        assertThat(response.getStatusCode().value()).isEqualTo(403);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("Access denied");
    }

    private HttpServletRequest request(String uri) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn(uri);
        return request;
    }
}
