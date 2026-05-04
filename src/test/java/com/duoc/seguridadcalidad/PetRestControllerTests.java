package com.duoc.seguridadcalidad;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.HttpServletRequest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PetRestControllerTests {

    @Mock
    private BackendService backendService;

    @Mock
    private JwtCookieService jwtCookieService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private PetRestController petRestController;

    private Map<String, Object> mockPet;

    @BeforeEach
    void setUp() {
        mockPet = new HashMap<>();
        mockPet.put("id", 1);
        mockPet.put("nombre", "Kou");
    }

    @Test
    void getAllShouldReturnPetsList() {
        List<Map<String, Object>> pets = Collections.singletonList(mockPet);
        when(backendService.getPets()).thenReturn(pets);

        ResponseEntity<List<Map<String, Object>>> response = petRestController.getAll();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(backendService, times(1)).getPets();
    }

    @Test
    void createShouldReturnUnauthorizedWhenTokenIsMissing() {
        when(jwtCookieService.extractToken(request)).thenReturn(null);

        ResponseEntity<Map<String, Object>> response = petRestController.create(request, mockPet);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void createShouldReturnCreatedWhenTokenIsPresent() {
        String token = "valid-token";
        when(jwtCookieService.extractToken(request)).thenReturn(token);
        when(backendService.createPet(eq(token), anyMap())).thenReturn(mockPet);

        ResponseEntity<Map<String, Object>> response = petRestController.create(request, mockPet);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Kou", response.getBody().get("nombre"));
    }

    @Test
    void deleteShouldReturnOkWhenTokenIsPresent() {
        String token = "valid-token";
        Integer petId = 1;
        when(jwtCookieService.extractToken(request)).thenReturn(token);
        when(backendService.deletePet(token, petId)).thenReturn(mockPet);

        ResponseEntity<Map<String, Object>> response = petRestController.delete(petId, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(backendService).deletePet(token, petId);
    }
}