package com.duoc.seguridadcalidad;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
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
class PatientRestControllerTests {

    @Mock
    private BackendService backendService;

    @Mock
    private JwtCookieService jwtCookieService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private PatientRestController patientRestController;

    // ── getAll ────────────────────────────────────────────────────────────────

    @Test
    void getAllShouldReturnUnauthorizedWhenTokenIsMissing() {
        when(jwtCookieService.extractToken(request)).thenReturn(null);

        ResponseEntity<List<Map<String, Object>>> response = patientRestController.getAll(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(backendService, never()).getPatients(any());
    }

    @Test
    void getAllShouldReturnPatientListWhenTokenIsPresent() {
        String token = "valid-token";
        List<Map<String, Object>> patients = List.of(
                Map.of("id", 1, "name", "Luna"),
                Map.of("id", 2, "name", "Simba")
        );
        when(jwtCookieService.extractToken(request)).thenReturn(token);
        when(backendService.getPatients(token)).thenReturn(patients);

        ResponseEntity<List<Map<String, Object>>> response = patientRestController.getAll(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        assertEquals("Luna", response.getBody().get(0).get("name"));
    }

    // ── create ────────────────────────────────────────────────────────────────

    @Test
    void createShouldReturnUnauthorizedWhenTokenIsMissing() {
        when(jwtCookieService.extractToken(request)).thenReturn(null);

        ResponseEntity<Map<String, Object>> response =
                patientRestController.create(request, Map.of("name", "Rocky"));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(backendService, never()).createPatient(any(), any());
    }

    @Test
    void createShouldReturnSavedPatientWhenTokenIsPresent() {
        String token = "valid-token";
        Map<String, Object> patient = Map.of("name", "Rocky", "species", "Perro");
        Map<String, Object> saved = Map.of("id", 3, "name", "Rocky", "species", "Perro");

        when(jwtCookieService.extractToken(request)).thenReturn(token);
        when(backendService.createPatient(token, patient)).thenReturn(saved);

        ResponseEntity<Map<String, Object>> response = patientRestController.create(request, patient);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(3, response.getBody().get("id"));
        assertEquals("Rocky", response.getBody().get("name"));
    }
}