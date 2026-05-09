package com.duoc.seguridadcalidad;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentRestControllerTests {

    @Mock
    private BackendService backendService;

    @Mock
    private JwtCookieService jwtCookieService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private AppointmentRestController appointmentRestController;

    // ── getAll ────────────────────────────────────────────────────────────────

    @Test
    void getAllShouldReturnUnauthorizedWhenTokenIsMissing() {
        when(jwtCookieService.extractToken(request)).thenReturn(null);

        ResponseEntity<List<Map<String, Object>>> response = appointmentRestController.getAll(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(backendService, never()).getAppointments(any());
    }

    @Test
    void getAllShouldReturnAppointmentListWhenTokenIsPresent() {
        String token = "valid-token";
        List<Map<String, Object>> appointments = List.of(
                Map.of("id", 1, "reason", "Control de rutina"),
                Map.of("id", 2, "reason", "Vacunación")
        );
        when(jwtCookieService.extractToken(request)).thenReturn(token);
        when(backendService.getAppointments(token)).thenReturn(appointments);

        ResponseEntity<List<Map<String, Object>>> response = appointmentRestController.getAll(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        assertEquals("Control de rutina", response.getBody().get(0).get("reason"));
    }

    // ── create ────────────────────────────────────────────────────────────────

    @Test
    void createShouldReturnUnauthorizedWhenTokenIsMissing() {
        when(jwtCookieService.extractToken(request)).thenReturn(null);

        ResponseEntity<Map<String, Object>> response =
                appointmentRestController.create(request, Map.of("reason", "Vacuna"));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(backendService, never()).createAppointment(any(), any());
    }

    @Test
    void createShouldReturnSavedAppointmentWhenTokenIsPresent() {
        String token = "valid-token";
        Map<String, Object> appointment = Map.of("reason", "Vacuna", "patientId", 1);
        Map<String, Object> saved = Map.of("id", 5, "reason", "Vacuna", "patientId", 1);

        when(jwtCookieService.extractToken(request)).thenReturn(token);
        when(backendService.createAppointment(token, appointment)).thenReturn(saved);

        ResponseEntity<Map<String, Object>> response = appointmentRestController.create(request, appointment);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(5, response.getBody().get("id"));
        assertEquals("Vacuna", response.getBody().get("reason"));
    }
}