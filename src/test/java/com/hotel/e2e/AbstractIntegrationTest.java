package com.hotel.e2e;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Exercice 5 — Classe de base partagée pour les tests d'intégration.
 *
 * Un seul conteneur PostgreSQL est démarré pour toute la suite de tests (static),
 * ce qui optimise le temps d'exécution.
 * @ServiceConnection configure automatiquement les propriétés Spring DataSource
 * pour pointer vers le conteneur Testcontainers.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public abstract class AbstractIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");
}
