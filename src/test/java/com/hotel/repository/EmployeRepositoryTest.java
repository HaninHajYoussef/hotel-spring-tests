package com.hotel.repository;

import com.hotel.model.Employe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exercice 3 — Tests de Repository avec @DataJpaTest
 * Contexte Spring minimal : uniquement la couche JPA + H2 en mémoire.
 * Rollback automatique entre chaque test (pas de pollution de données).
 */
@DataJpaTest
class EmployeRepositoryTest {

    @Autowired
    EmployeRepository repository;

    @BeforeEach
    void setUp() {
        // Étape 1 — Insertion des données de test
        repository.save(new Employe("Salah", "Informatique", 3500.0));
        repository.save(new Employe("Eya",   "RH",           2800.0));
        repository.save(new Employe("Amar",  "Informatique", 4200.0));
    }

    // =========================================================
    // Étape 2 — findByDepartement
    // =========================================================

    @Test
    @DisplayName("findByDepartement 'Informatique' → retourne exactement 2 employés")
    void findByDepartement_informatique_devrait_retournerDeuxEmployes() {
        List<Employe> employes = repository.findByDepartement("Informatique");

        assertThat(employes).hasSize(2);
    }

    @Test
    @DisplayName("findByDepartement 'Informatique' → retourne Salah et Amar")
    void findByDepartement_informatique_devrait_retournerSalahEtAmar() {
        List<Employe> employes = repository.findByDepartement("Informatique");

        assertThat(employes)
                .extracting(Employe::getNom)
                .containsExactlyInAnyOrder("Salah", "Amar");
    }

    // =========================================================
    // Étape 3 — findBySalaireSuperieurA
    // =========================================================

    @Test
    @DisplayName("findBySalaireSuperieurA(3000) → retourne Salah et Amar, pas Eya")
    void findBySalaireSuperieurA_seuil3000_devrait_retournerSalahEtAmar() {
        List<Employe> employes = repository.findBySalaireSuperieurA(3000.0);

        assertThat(employes)
                .extracting(Employe::getNom)
                .containsExactlyInAnyOrder("Salah", "Amar")
                .doesNotContain("Eya");
    }

    @Test
    @DisplayName("findBySalaireSuperieurA(5000) → liste vide (personne au-dessus)")
    void findBySalaireSuperieurA_seuilTresHaut_devrait_retournerListeVide() {
        List<Employe> employes = repository.findBySalaireSuperieurA(5000.0);

        assertThat(employes).isEmpty();
    }

    // =========================================================
    // Étape 4 — Cas vide
    // =========================================================

    @Test
    @DisplayName("findByDepartement 'Comptabilité' → liste vide")
    void findByDepartement_departementInexistant_devrait_retournerListeVide() {
        List<Employe> employes = repository.findByDepartement("Comptabilité");

        assertThat(employes).isEmpty();
    }
}
