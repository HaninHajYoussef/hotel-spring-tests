package com.hotel.service;

import com.hotel.exception.ClientNotFoundException;
import com.hotel.model.Client;
import com.hotel.model.Facture;
import com.hotel.repository.ClientRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * Exercice 2 — Isolation avec Mockito
 * Aucune vraie BDD, aucun contexte Spring — tests purement unitaires.
 */
@ExtendWith(MockitoExtension.class)
class FacturationServiceTest {

    @Mock
    ClientRepository clientRepository;

    @Mock
    NotificationService notificationService;

    @InjectMocks
    FacturationService facturationService;

    // =========================================================
    // Étape 2 — Cas nominal
    // =========================================================

    @Test
    @DisplayName("Client existant → facture créée avec le bon montant")
    void genererFacture_clientExistant_devrait_retournerFactureAvecMontantCorrect() {
        // Given
        Client client = new Client("Alice", "contact@acme.com");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        // When
        Facture facture = facturationService.genererFacture(1L, 250.0);

        // Then
        assertThat(facture).isNotNull();
        assertThat(facture.getMontant()).isEqualTo(250.0);
    }

    // =========================================================
    // Étape 3 — Vérification des interactions
    // =========================================================

    @Test
    @DisplayName("Génération facture → email envoyé une seule fois avec les bons arguments")
    void genererFacture_clientExistant_devrait_envoyerEmailUneSeuleFois() {
        // Given
        Client client = new Client("Alice", "contact@acme.com");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        // When
        facturationService.genererFacture(1L, 250.0);

        // Then — vérification d'interaction
        verify(notificationService, times(1))
                .envoyerEmail("contact@acme.com", "Votre facture : 250.0€");
    }

    // =========================================================
    // Étape 4 — Cas d'erreur
    // =========================================================

    @Test
    @DisplayName("Client introuvable → ClientNotFoundException levée")
    void genererFacture_clientInexistant_devrait_lancerClientNotFoundException() {
        // Given
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> facturationService.genererFacture(99L, 100.0))
                .isInstanceOf(ClientNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Client introuvable → aucun email envoyé")
    void genererFacture_clientInexistant_devrait_nePasEnvoyerEmail() {
        // Given
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        // When
        try {
            facturationService.genererFacture(99L, 100.0);
        } catch (ClientNotFoundException ignored) {
            // exception attendue
        }

        // Then — vérification d'interaction : jamais appelé
        verify(notificationService, never()).envoyerEmail(anyString(), anyString());
    }
}
