package com.hotel.performance;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * Exercice 6 — Tests de Performance avec Gatling
 *
 * SLOs définis AVANT l'exécution :
 * ---------------------------------
 * 1. Temps de réponse : GET /api/employes ≤ 300ms au 95e percentile
 * 2. Taux d'erreur : < 1% des requêtes doivent échouer
 * 3. Charge cible (test normal) : 30 utilisateurs simultanés sur 10 secondes
 * 4. Charge stress : 200 utilisateurs sur 20 secondes (point de rupture)
 *
 * COMMENT LANCER :
 *   1. Démarrer l'application : ./mvnw spring-boot:run
 *   2. Dans un autre terminal : ./mvnw gatling:test
 *   3. Ouvrir le rapport dans : target/gatling/
 *
 * MÉTRIQUES CLÉS À RELEVER dans le rapport :
 *   - Temps de réponse moyen (mean)
 *   - 95e percentile (p95)
 *   - Débit (req/s)
 *   - Taux d'erreur (%)
 */
public class EmployeSimulation extends Simulation {

    // =========================================================
    // Configuration HTTP
    // =========================================================
    HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://localhost:8080")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json");

    // =========================================================
    // Scénario : consultation des employés
    // =========================================================
    ScenarioBuilder scenario = scenario("Consultation des employés")
            // Requête 1 : liste complète
            .exec(
                    http("GET /api/employes")
                            .get("/api/employes")
                            .check(status().is(200))
            )
            .pause(1) // pause d'1 seconde entre les requêtes (simulation utilisateur réel)
            // Requête 2 : un employé par ID
            .exec(
                    http("GET /api/employes/1")
                            .get("/api/employes/1")
                            .check(status().is(200))
            );

    // =========================================================
    // Scénario de stress : POST + GET (charge élevée)
    // =========================================================
    ScenarioBuilder scenarioStress = scenario("Stress : création et lecture")
            .exec(
                    http("POST /api/employes")
                            .post("/api/employes")
                            .body(StringBody("{\"nom\": \"TestUser\", \"departement\": \"IT\", \"salaire\": 3000}"))
                            .check(status().is(201))
            )
            .pause(1)
            .exec(
                    http("GET /api/employes")
                            .get("/api/employes")
                            .check(status().is(200))
            );

    {
        setUp(
                // -----------------------------------------------
                // Test de charge normale (30 users / 10s)
                // -----------------------------------------------
                scenario.injectOpen(
                        rampUsers(30).during(10) // montée progressive vers 30 utilisateurs
                )
        )
        .protocols(httpProtocol)
        .assertions(
                // SLO 1 : p95 < 300ms
                global().responseTime().percentile(95).lt(300),
                // SLO 2 : taux de succès > 99%
                global().successfulRequests().percent().gt(99.0)
        );

        /*
         * -------------------------------------------------------
         * ÉTAPE 4 — TEST DE STRESS (décommenter pour lancer) :
         * -------------------------------------------------------
         * setUp(
         *     scenarioStress.injectOpen(
         *         rampUsers(200).during(20)
         *     )
         * ).protocols(httpProtocol)
         *  .assertions(
         *     global().responseTime().percentile(95).lt(300),
         *     global().successfulRequests().percent().gt(99.0)
         * );
         *
         * OBSERVATION ATTENDUE :
         * Avec 200 users, le p95 dépasse probablement 300ms et le taux d'erreur
         * augmente. Le point de dégradation se situe généralement autour de
         * 80-120 users simultanés selon les ressources machine.
         * -------------------------------------------------------
         */
    }
}
