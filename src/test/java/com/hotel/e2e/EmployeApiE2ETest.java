package com.hotel.e2e;

import com.hotel.dto.EmployeDTO;
import com.hotel.model.Employe;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exercice 5 — Tests E2E avec Testcontainers
 *
 * POURQUOI TESTCONTAINERS PLUTÔT QUE H2 ?
 * -----------------------------------------
 * Testcontainers démarre un vrai conteneur PostgreSQL, ce qui garantit que les tests
 * s'exécutent dans un environnement identique à la production. H2 ne supporte pas
 * toutes les fonctionnalités PostgreSQL (types JSON, full-text search, fonctions
 * spécifiques, comportements de contraintes différents), ce qui peut masquer des bugs
 * qui n'apparaissent qu'en production. Testcontainers est donc indispensable pour
 * tester des requêtes SQL complexes ou des comportements spécifiques au moteur.
 *
 * QUAND H2 RESTE APPROPRIÉ ?
 * --------------------------
 * H2 reste un excellent choix pour les tests de repository simples (@DataJpaTest)
 * quand on teste uniquement la logique JPQL standard, sans fonctionnalités
 * spécifiques à un moteur. Il est plus rapide à démarrer et ne nécessite pas Docker.
 */
class EmployeApiE2ETest extends AbstractIntegrationTest {

    @Autowired
    TestRestTemplate restTemplate;

    // =========================================================
    // Étape 2 — Créer et récupérer un employé
    // =========================================================

    @Test
    @DisplayName("E2E : POST crée un employé, GET le récupère par ID")
    void creerEtRecupererEmploye_devrait_fonctionnerDeBootEnBas() {
        // 1. Créer un employé via POST
        EmployeDTO dto = new EmployeDTO("Salah", "Informatique", 3500.0);
        ResponseEntity<Employe> createResponse =
                restTemplate.postForEntity("/api/employes", dto, Employe.class);

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Employe employe = createResponse.getBody();
        assertThat(employe).isNotNull();
        assertThat(employe.getId()).isNotNull();

        // 2. Récupérer via GET par ID
        ResponseEntity<Employe> getResponse =
                restTemplate.getForEntity("/api/employes/" + employe.getId(), Employe.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody().getNom()).isEqualTo("Salah");
    }

    // =========================================================
    // Étape 3 — Supprimer un employé
    // =========================================================

    @Test
    @DisplayName("E2E : POST crée un employé, DELETE le supprime, GET retourne 404")
    void creerSupprimerEmploye_devrait_retourner404AprèsSuppression() {
        // 1. Créer un employé
        EmployeDTO dto = new EmployeDTO("Eya", "RH", 2800.0);
        ResponseEntity<Employe> createResponse =
                restTemplate.postForEntity("/api/employes", dto, Employe.class);

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long id = createResponse.getBody().getId();

        // 2. Supprimer via DELETE
        restTemplate.delete("/api/employes/" + id);

        // 3. Vérifier que GET retourne 404
        ResponseEntity<String> getResponse =
                restTemplate.getForEntity("/api/employes/" + id, String.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
