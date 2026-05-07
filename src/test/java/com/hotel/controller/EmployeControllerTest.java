package com.hotel.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.dto.EmployeDTO;
import com.hotel.exception.EmployeNotFoundException;
import com.hotel.model.Employe;
import com.hotel.service.EmployeService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Exercice 4 — Tests de Contrôleur REST avec MockMvc
 * Contexte Spring minimal : @WebMvcTest uniquement (pas de BDD, pas de services réels).
 */
@WebMvcTest(value = EmployeController.class, excludeAutoConfiguration = SecurityAutoConfiguration.class)
class EmployeControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    EmployeService service;

    // =========================================================
    // Étape 2 — GET /api/employes
    // =========================================================

    @Test
    @DisplayName("GET /api/employes → 200 et liste des employés en JSON")
    void listerTous_devrait_retournerStatut200AvecListeJSON() throws Exception {
        // Given
        Employe e1 = new Employe("Salah", "Informatique", 3500.0);
        Employe e2 = new Employe("Eya", "RH", 2800.0);
        when(service.listerTous()).thenReturn(List.of(e1, e2));

        // When / Then
        mockMvc.perform(get("/api/employes")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Salah"))
                .andExpect(jsonPath("$[1].nom").value("Eya"));
    }

    // =========================================================
    // Étape 3 — GET /api/employes/{id} — ressource introuvable
    // =========================================================

    @Test
    @DisplayName("GET /api/employes/99 → 404 si employé inexistant")
    void trouverParId_employeInexistant_devrait_retourner404() throws Exception {
        // Given
        when(service.trouverParId(99L))
                .thenThrow(new EmployeNotFoundException("Employé introuvable : 99"));

        // When / Then
        mockMvc.perform(get("/api/employes/99")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/employes/1 → 200 et données de l'employé")
    void trouverParId_employeExistant_devrait_retourner200() throws Exception {
        // Given
        Employe employe = new Employe("Salah", "Informatique", 3500.0);
        when(service.trouverParId(1L)).thenReturn(employe);

        // When / Then
        mockMvc.perform(get("/api/employes/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Salah"))
                .andExpect(jsonPath("$.departement").value("Informatique"));
    }

    // =========================================================
    // Étape 4 — POST avec corps invalide (validation Bean)
    // =========================================================

    @Test
    @DisplayName("POST /api/employes avec nom vide et salaire négatif → 400 Bad Request")
    void creer_donneesInvalides_devrait_retourner400SansAppelerLeService() throws Exception {
        // When / Then
        mockMvc.perform(post("/api/employes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\": \"\", \"departement\": \"IT\", \"salaire\": -500}"))
                .andExpect(status().isBadRequest());

        // Vérification : le service n'a jamais été appelé car la validation a rejeté la requête
        verify(service, never()).creer(any(EmployeDTO.class));
    }

    @Test
    @DisplayName("POST /api/employes avec données valides → 201 Created")
    void creer_donneesValides_devrait_retourner201() throws Exception {
        // Given
        EmployeDTO dto = new EmployeDTO("Amar", "Informatique", 4200.0);
        Employe employe = new Employe("Amar", "Informatique", 4200.0);
        when(service.creer(any(EmployeDTO.class))).thenReturn(employe);

        // When / Then
        mockMvc.perform(post("/api/employes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Amar"));
    }
}
