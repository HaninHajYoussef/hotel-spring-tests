package com.hotel.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Exercice 1 — Tests Unitaires avec JUnit 5 et TDD
 * Cycle appliqué : Red → Green → Refactor sur calculerPrixTotal
 */
class ReservationServiceTest {

    ReservationService service;

    @BeforeEach
    void setUp() {
        service = new ReservationService();
    }

    // =========================================================
    // calculerPrixTotal
    // =========================================================

    @Test
    @DisplayName("Séjour de 3 nuits sans remise → prix plein")
    void calculerPrixTotal_sejourCourt_devrait_appliquerPrixPlein() {
        // Given
        double prixParNuit = 100.0;
        int nombreNuits = 3;

        // When
        double total = service.calculerPrixTotal(prixParNuit, nombreNuits);

        // Then
        assertThat(total).isEqualTo(300.0);
    }

    @Test
    @DisplayName("Séjour de 7 nuits → remise de 10% appliquée")
    void calculerPrixTotal_sejourLong_devrait_appliquerRemiseDixPourcent() {
        // Given
        double prixParNuit = 100.0;
        int nombreNuits = 7;

        // When
        double total = service.calculerPrixTotal(prixParNuit, nombreNuits);

        // Then
        assertThat(total).isEqualTo(630.0); // 700 - 10% = 630
    }

    @Test
    @DisplayName("Prix par nuit négatif → IllegalArgumentException")
    void calculerPrixTotal_prixNegatif_devrait_lancerException() {
        // When / Then
        assertThrows(IllegalArgumentException.class,
                () -> service.calculerPrixTotal(-50.0, 3));
    }

    @Test
    @DisplayName("Séjour de 10 nuits → remise de 10% appliquée")
    void calculerPrixTotal_dixNuits_devrait_appliquerRemise() {
        double total = service.calculerPrixTotal(200.0, 10);
        assertThat(total).isEqualTo(1800.0); // 2000 - 10% = 1800
    }

    // =========================================================
    // verifierDisponibilite
    // =========================================================

    @Test
    @DisplayName("Dates valides → disponibilité confirmée")
    void verifierDisponibilite_datesValides_devrait_retournerVrai() {
        // Given
        LocalDate debut = LocalDate.of(2025, 6, 1);
        LocalDate fin   = LocalDate.of(2025, 6, 5);

        // When
        boolean resultat = service.verifierDisponibilite(debut, fin);

        // Then
        assertThat(resultat).isTrue();
    }

    @Test
    @DisplayName("Date de début null → IllegalArgumentException")
    void verifierDisponibilite_dateDebutNull_devrait_lancerException() {
        assertThrows(IllegalArgumentException.class,
                () -> service.verifierDisponibilite(null, LocalDate.now()));
    }

    @Test
    @DisplayName("Date de fin null → IllegalArgumentException")
    void verifierDisponibilite_dateFinNull_devrait_lancerException() {
        assertThrows(IllegalArgumentException.class,
                () -> service.verifierDisponibilite(LocalDate.now(), null));
    }

    // =========================================================
    // genererCodeConfirmation
    // =========================================================

    @Test
    @DisplayName("Code de confirmation commence par 'HOTEL-'")
    void genererCodeConfirmation_devrait_commencerParHOTEL() {
        String code = service.genererCodeConfirmation();
        assertThat(code).startsWith("HOTEL-");
    }

    @Test
    @DisplayName("Code de confirmation a une longueur totale de 12 caractères")
    void genererCodeConfirmation_devrait_avoirLongueurDouze() {
        String code = service.genererCodeConfirmation();
        assertThat(code).hasSize(12); // "HOTEL-" (6) + 6 chiffres = 12
    }

    @Test
    @DisplayName("La partie numérique du code contient exactement 6 chiffres")
    void genererCodeConfirmation_partieNumerique_devrait_avoirSixChiffres() {
        String code = service.genererCodeConfirmation();
        String partieNumerique = code.substring(6);
        assertThat(partieNumerique).matches("\\d{6}");
    }
}
