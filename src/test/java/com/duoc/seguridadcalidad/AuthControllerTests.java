package com.duoc.seguridadcalidad;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTests {

    @Mock
    private BackendService backendService;

    @Mock
    private JwtCookieService jwtCookieService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private AuthController authController;

    // ── login ─────────────────────────────────────────────────────────────────

    @Test
    void loginShouldReturnNoContentAndSetCookieWhenCredentialsAreValid() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setUsername("admin");
        authRequest.setPassword("pass");

        AuthResponse authResponse = new AuthResponse("jwt-token");

        when(backendService.login(authRequest)).thenReturn(authResponse);

        org.springframework.http.ResponseCookie cookie =
                org.springframework.http.ResponseCookie.from("auth", "jwt-token").build();
        when(jwtCookieService.createAuthCookie("jwt-token")).thenReturn(cookie);

        ResponseEntity<?> response = authController.createAuthenticationToken(authRequest);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNotNull(response.getHeaders().get("Set-Cookie"));
    }

    @Test
    void loginShouldReturnBackendStatusWhenHttpStatusCodeExceptionIsThrown() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setUsername("admin");
        authRequest.setPassword("wrong");

        when(backendService.login(authRequest))
                .thenThrow(HttpClientErrorException.create(
                        HttpStatus.UNAUTHORIZED, "Unauthorized", null, null, null));

        ResponseEntity<?> response = authController.createAuthenticationToken(authRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void loginShouldReturnServiceUnavailableWhenBackendIsDown() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setUsername("admin");
        authRequest.setPassword("pass");

        when(backendService.login(authRequest))
                .thenThrow(new ResourceAccessException("Connection refused"));

        ResponseEntity<?> response = authController.createAuthenticationToken(authRequest);

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("El servicio de backend no está disponible.", response.getBody());
    }

    @Test
    void loginShouldReturnInternalServerErrorWhenUnexpectedExceptionOccurs() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setUsername("admin");
        authRequest.setPassword("pass");

        when(backendService.login(authRequest))
                .thenThrow(new RuntimeException("Unexpected error"));

        ResponseEntity<?> response = authController.createAuthenticationToken(authRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Error interno del servidor", response.getBody());
    }

    // ── logout ────────────────────────────────────────────────────────────────

    @Test
    void logoutShouldReturnNoContentAndClearCookie() {
        org.springframework.http.ResponseCookie clearedCookie =
                org.springframework.http.ResponseCookie.from("auth", "").maxAge(0).build();
        when(jwtCookieService.clearAuthCookie()).thenReturn(clearedCookie);

        ResponseEntity<Void> response = authController.logout();

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNotNull(response.getHeaders().get("Set-Cookie"));
        verify(jwtCookieService).clearAuthCookie();
    }

    // ── session ───────────────────────────────────────────────────────────────

    @Test
    void sessionShouldReturnNoContentWhenTokenIsPresent() {
        when(jwtCookieService.extractToken(request)).thenReturn("valid-token");

        ResponseEntity<Void> response = authController.session(request);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    void sessionShouldReturnUnauthorizedWhenTokenIsMissing() {
        when(jwtCookieService.extractToken(request)).thenReturn(null);

        ResponseEntity<Void> response = authController.session(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
}