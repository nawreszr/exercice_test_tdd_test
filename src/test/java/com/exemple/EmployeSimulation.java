package com.exemple;

/*
 * ============================================================================
 * EXERCICE 6 : TESTS DE PERFORMANCE AVEC GATLING
 * ============================================================================
 *
 * ÉTAPE 1 : DÉFINITION DES SLOS (SERVICE LEVEL OBJECTIVES)
 * ============================================================================
 *
 * Avant d'écrire le test, nous définissons nos objectifs de performance :
 *
 * 1. TEMPS DE RÉPONSE MAXIMUM ACCEPTABLE :
 *    - Pour GET /api/employes (liste) : 300ms au 95e percentile
 *    - Pour GET /api/employes/{id} : 200ms au 95e percentile
 *    - Pour POST /api/employes : 500ms au 95e percentile
 *
 * 2. TAUX D'ERREUR MAXIMAL :
 *    - Tolérance : < 1% d'erreurs (HTTP 5xx ou timeouts)
 *    - Objectif : 0% d'erreur en charge normale
 *
 * 3. CHARGE CIBLE (Charge normale) :
 *    - 30 utilisateurs simultanés
 *    - Montée en charge progressive sur 10 secondes
 *    - Durée du test : 1 minute
 *    - Débit visé : ~100 requêtes/seconde
 *
 * 4. CHARGE DE STRESS (Étape 4) :
 *    - 200 utilisateurs simultanés
 *    - Montée en charge progressive sur 20 secondes
 *    - Objectif : identifier le point de dégradation
 *
 * ============================================================================
 */

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;
import io.gatling.javaapi.core.CoreDsl.*;
import io.gatling.javaapi.http.HttpDsl.*;

import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class EmployeSimulation extends Simulation {

    // Configuration HTTP
    HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://localhost:8080")  // URL de l'application
            .acceptHeader("application/json")
            .contentTypeHeader("application/json")
            .userAgentHeader("Gatling Performance Test")
            .check(status().not().is(500))  // Vérifie pas d'erreur 500
            .check(status().not().is(404)); // Vérifie pas d'erreur 404

    // Données de test pour les POST
    private static final String[] NOMS = {"Salah", "Amar", "Eya", "Karim", "Sofia", "Ahmed", "Leila", "Mohamed"};
    private static final String[] DEPARTEMENTS = {"Informatique", "RH", "Commercial", "Marketing", "Finance", "Logistique"};
    private static final double[] SALAIRES = {2500, 3000, 3500, 4000, 4500, 5000};

    // Feeder pour générer des données aléatoires
    Feeder<Object> employeFeeder =
            Iterator<String> iterator = NOMS.iterator();
        return iterator;
    ;

    // Scénario de test (Charge normale - 30 utilisateurs)
    ScenarioBuilder scenarioNormal = scenario("Consultation employés - Charge normale")
            // Faire une pause aléatoire entre les requêtes
            .pause(1, 3)

            // 1. GET /api/employes - Liste de tous les employés
            .exec(http("GET - Liste tous les employés")
                    .get("/api/employes")
                    .check(status().is(200))
                    .check(jsonPath("$").isArray())
                    .check(jmesPath("length()").gt(0))
            )
            .pause(1)

            // 2. GET /api/employes/{id} - Récupération par ID
            .exec(http("GET - Employé par ID (id=1)")
                    .get("/api/employes/1")
                    .check(status().is(200))
                    .check(jsonPath("$.id").is(1))
            )
            .pause(1)

            // 3. GET /api/employes/{id} - id=2
            .exec(http("GET - Employé par ID (id=2)")
                    .get("/api/employes/2")
                    .check(status().is(200))
                    .check(jsonPath("$.id").is(2))
            )
            .pause(1)

            // 4. GET /api/employes/{id} - id=3
            .exec(http("GET - Employé par ID (id=3)")
                    .get("/api/employes/3")
                    .check(status().is(200))
                    .check(jsonPath("$.id").is(3))
            )
            .pause(1)

            // 5. POST /api/employes - Création d'un employé (optionnel)
            .exec(http("POST - Créer employé")
                    .post("/api/employes")
                    .body(StringBody(session -> {
                        int index = (int)(Math.random() * NOMS.length);
                        int deptIndex = (int)(Math.random() * DEPARTEMENTS.length);
                        int salaireIndex = (int)(Math.random() * SALAIRES.length);
                        return String.format(
                                "{\"nom\": \"Test-%d-%s\", \"departement\": \"%s\", \"salaire\": %.0f}",
                                System.currentTimeMillis(),
                                NOMS[index],
                                DEPARTEMENTS[deptIndex],
                                SALAIRES[salaireIndex]
                        );
                    }))
                    .check(status().is(201))
                    .check(jsonPath("$.id").saveAs("createdId"))
            );

    // Scénario de stress (200 utilisateurs)
    ScenarioBuilder scenarioStress = scenario("Consultation employés - Test de charge")
            .pause(0, 1)  // Pauses plus courtes pour plus de stress
            .exec(http("GET - Liste tous les employés (stress)")
                    .get("/api/employes")
                    .check(status().is(200))
            )
            .pause(0, 1)
            .exec(http("GET - Employé aléatoire (stress)")
                    .get("/api/employes/#{randomId}")
                    .check(status().is(200))
            )
            .pause(0, 1)
            .exec(http("POST - Création rapide (stress)")
                    .post("/api/employes")
                    .body(StringBody("{\"nom\": \"StressTest\", \"departement\": \"Performance\", \"salaire\": 5000}"))
                    .check(status().is(201))
            );

    // Configuration de la simulation
    {
        // SESSION FEEDER - Fournit des ID aléatoires pour les requêtes
        setUp(
                // Scénario de charge normale
                scenarioNormal.injectOpen(
                                rampUsers(30).during(Duration.ofSeconds(10)),  // Monte à 30 utilisateurs en 10s
                                constantUsersPerSec(5).during(Duration.ofSeconds(30)),  // Maintient 5 req/s pendant 30s
                                rampUsers(0).during(Duration.ofSeconds(5))     // Redescend doucement
                        ).protocols(httpProtocol)
                        .assertions(
                                // SLOs pour GET /api/employes
                                global().responseTime().percentile(95).lt(300),    // 95% des réponses < 300ms
                                global().successfulRequests().percent().gt(99.0),  // Taux de succès > 99%
                                global().responseTime().max().lt(1000),            // Max < 1 seconde
                                global().responseTime().mean().lt(200)              // Moyenne < 200ms
                        )
        );
    }

    // Configuration pour le test de stress (décommenter pour l'utiliser)
    // Cette méthode est séparée pour le test de stress de l'étape 4
    public static class EmployeStressSimulation extends Simulation {

        HttpProtocolBuilder httpProtocol = http
                .baseUrl("http://localhost:8080")
                .acceptHeader("application/json");

        ScenarioBuilder scenarioStress = scenario("Test de charge - 200 utilisateurs")
                .pause(0, 1)
                .exec(http("GET /api/employes")
                        .get("/api/employes")
                        .check(status().is(200))
                )
                .pause(0, 1)
                .exec(http("GET /api/employes/1")
                        .get("/api/employes/1")
                        .check(status().is(200))
                )
                .pause(0, 1)
                .exec(http("GET /api/employes/2")
                        .get("/api/employes/2")
                        .check(status().is(200))
                );

        {
            setUp(
                    scenarioStress.injectOpen(
                                    rampUsers(200).during(Duration.ofSeconds(20)),  // 200 utilisateurs en 20s
                                    constantUsersPerSec(20).during(Duration.ofSeconds(30)),  // 20 req/s pendant 30s
                                    rampUsers(0).during(Duration.ofSeconds(10))
                            ).protocols(httpProtocol)
                            .assertions(
                                    global().responseTime().percentile(95).lt(1000),  // Moins strict pour le stress
                                    global().successfulRequests().percent().gt(95.0)
                            )
            );
        }
    }
}