# Hotel Spring Boot — Corrections des 7 Exercices
**Formateur : Wahid Hamdi**

## Structure du projet

```
hotel-spring-tests/
├── src/
│   ├── main/java/com/hotel/
│   │   ├── HotelApplication.java
│   │   ├── controller/
│   │   │   ├── EmployeController.java
│   │   │   └── GlobalExceptionHandler.java
│   │   ├── dto/
│   │   │   └── EmployeDTO.java
│   │   ├── exception/
│   │   │   ├── ClientNotFoundException.java
│   │   │   └── EmployeNotFoundException.java
│   │   ├── model/
│   │   │   ├── Client.java
│   │   │   ├── Employe.java
│   │   │   └── Facture.java
│   │   ├── repository/
│   │   │   ├── ClientRepository.java
│   │   │   └── EmployeRepository.java
│   │   ├── security/
│   │   │   ├── DemoVulnerabilitesController.java
│   │   │   └── SecurityConfig.java
│   │   └── service/
│   │       ├── EmployeService.java
│   │       ├── FacturationService.java
│   │       ├── NotificationService.java
│   │       └── ReservationService.java
│   └── test/java/com/hotel/
│       ├── controller/
│       │   └── EmployeControllerTest.java        ← Exercice 4
│       ├── e2e/
│       │   ├── AbstractIntegrationTest.java      ← Exercice 5
│       │   └── EmployeApiE2ETest.java            ← Exercice 5
│       ├── performance/
│       │   └── EmployeSimulation.java            ← Exercice 6
│       ├── repository/
│       │   └── EmployeRepositoryTest.java        ← Exercice 3
│       └── service/
│           ├── FacturationServiceTest.java       ← Exercice 2
│           └── ReservationServiceTest.java       ← Exercice 1
├── pom.xml
└── README.md
```

---

## Exercice 1 — Tests Unitaires JUnit 5 + TDD
**Fichier :** `ReservationServiceTest.java`

### Cycle TDD appliqué sur `calculerPrixTotal` :
1. **RED** → Écrire les tests avant l'implémentation → ils échouent
2. **GREEN** → Implémenter `calculerPrixTotal` → tous passent
3. **REFACTOR** → Nettoyer sans casser les tests

### Tests couverts (11 tests au total) :
| Méthode testée | Scénario | Résultat attendu |
|---|---|---|
| `calculerPrixTotal` | 3 nuits × 100€ | 300€ (pas de remise) |
| `calculerPrixTotal` | 7 nuits × 100€ | 630€ (remise -10%) |
| `calculerPrixTotal` | prix négatif | `IllegalArgumentException` |
| `calculerPrixTotal` | 10 nuits × 200€ | 1800€ |
| `verifierDisponibilite` | dates valides | `true` |
| `verifierDisponibilite` | date début null | `IllegalArgumentException` |
| `verifierDisponibilite` | date fin null | `IllegalArgumentException` |
| `genererCodeConfirmation` | format préfixe | commence par `"HOTEL-"` |
| `genererCodeConfirmation` | longueur totale | 12 caractères |
| `genererCodeConfirmation` | partie numérique | 6 chiffres |

### Lancer les tests :
```bash
./mvnw test -Dtest=ReservationServiceTest
```

### Vérifier la couverture (IntelliJ) :
`Run → Run with Coverage → ReservationServiceTest`
Objectif : **≥ 80%** sur `ReservationService`

---

## Exercice 2 — Isolation avec Mockito
**Fichier :** `FacturationServiceTest.java`

### Points clés :
- `@ExtendWith(MockitoExtension.class)` → pas de contexte Spring, ultra-rapide
- `@Mock` → crée un faux objet (ClientRepository, NotificationService)
- `@InjectMocks` → injecte les mocks dans FacturationService
- `when(...).thenReturn(...)` → stub (simuler un comportement)
- `verify(...)` → vérifier qu'une méthode a bien été appelée

```bash
./mvnw test -Dtest=FacturationServiceTest
```

---

## Exercice 3 — Tests de Repository @DataJpaTest
**Fichier :** `EmployeRepositoryTest.java`

### Points clés :
- `@DataJpaTest` → contexte minimal JPA + H2 en mémoire
- Rollback automatique entre chaque test (données propres)
- `@BeforeEach` → insert des données fraîches avant chaque test
- AssertJ fluent : `.extracting().containsExactlyInAnyOrder()`

```bash
./mvnw test -Dtest=EmployeRepositoryTest
```

---

## Exercice 4 — Tests de Contrôleur REST @WebMvcTest
**Fichier :** `EmployeControllerTest.java`

### Points clés :
- `@WebMvcTest(EmployeController.class)` → contexte minimal HTTP
- `@MockBean` → mock Spring géré par le contexte
- `MockMvc` → simule les requêtes HTTP sans serveur réel
- `jsonPath("$[0].nom")` → vérifie le contenu JSON de la réponse
- `@Valid` testé : corps invalide → 400 sans appeler le service

```bash
./mvnw test -Dtest=EmployeControllerTest
```

---

## Exercice 5 — Tests E2E Testcontainers
**Fichiers :** `AbstractIntegrationTest.java` + `EmployeApiE2ETest.java`

### Prérequis :
- **Docker doit être démarré** sur votre machine

### Points clés :
- `@SpringBootTest(webEnvironment = RANDOM_PORT)` → serveur réel
- `@Testcontainers` + `@Container` → démarre PostgreSQL 16 dans Docker
- `@ServiceConnection` → configure la DataSource automatiquement
- Conteneur `static` → partagé entre tous les tests (démarré une seule fois)
- `TestRestTemplate` → appels HTTP réels vers le serveur de test

```bash
./mvnw test -Dtest=EmployeApiE2ETest
```

### Pourquoi Testcontainers > H2 ?
> Testcontainers démarre un vrai PostgreSQL identique à la production,
> contrairement à H2 qui ne supporte pas toutes les fonctionnalités PostgreSQL
> (types JSON, fonctions spécifiques, contraintes différentes).
> H2 reste approprié pour les tests JPQL simples où la rapidité prime.

---

## Exercice 6 — Tests de Performance Gatling
**Fichier :** `EmployeSimulation.java`

### SLOs définis :
| Métrique | Seuil |
|---|---|
| Temps réponse p95 | < 300ms |
| Taux d'erreur | < 1% |
| Charge normale | 30 users / 10s |
| Charge stress | 200 users / 20s |

### Lancer le test de performance :
```bash
# Terminal 1 : démarrer l'application
./mvnw spring-boot:run

# Terminal 2 : lancer Gatling
./mvnw gatling:test
```

### Rapport :
```
target/gatling/employesimulation-YYYYMMDD-HHMMSS/index.html
```

### 4 métriques clés à relever :
1. **Temps de réponse moyen** (mean)
2. **95e percentile** (p95)
3. **Débit** (req/s)
4. **Taux d'erreur** (%)

### Test de stress :
Décommenter le bloc `scenarioStress` dans `EmployeSimulation.java` et relancer.
Observer le point de dégradation (~80-120 users selon la machine).

---

## Exercice 7 — Sécurité SAST + DAST

### Partie A — OWASP Dependency Check
```bash
./mvnw dependency-check:check
# Rapport : target/dependency-check-report.html
```
Rechercher : nom de la dépendance, score CVSS, identifiant CVE.
Le build échoue si CVSS ≥ 7.

### Partie B — SpotBugs + Find Security Bugs
```bash
# Étape 1 : Décommenter les failles dans DemoVulnerabilitesController.java
# Étape 2 : Lancer SpotBugs
./mvnw spotbugs:check
# → Détecte SQL_INJECTION_JPA et HARD_CODE_KEY

# Étape 3 : Re-commenter/corriger les failles
# Étape 4 : Relancer → aucun warning
./mvnw spotbugs:check
```

### Partie C — OWASP ZAP (DAST)
```bash
# Terminal 1 : démarrer l'app
./mvnw spring-boot:run

# Terminal 2 : lancer ZAP
docker run --rm \
  --network host \
  -v $(pwd):/zap/wrk \
  ghcr.io/zaproxy/zaproxy:stable \
  zap-baseline.py \
  -t http://localhost:8080 \
  -r zap-report.html

# Rapport généré : ./zap-report.html
```

**Avant** SecurityConfig → alertes Medium : CSP manquant, X-Frame-Options manquant, HSTS manquant
**Après** SecurityConfig → ces alertes disparaissent

### Résumé SAST vs DAST :
| | SAST (SpotBugs, Dep-Check) | DAST (OWASP ZAP) |
|---|---|---|
| **Quand** | Sans exécuter l'app | App en cours d'exécution |
| **Détecte** | Injections SQL dans le code, secrets en dur, CVE dans dépendances | Headers manquants, vulnérabilités actives, config runtime |
| **Ne détecte pas** | Problèmes de configuration runtime | Code non exécuté, dépendances non chargées |
| **Complémentarité** | Idéal en CI dès le commit | Idéal en staging avant déploiement |

---

## Lancer tous les tests d'un coup
```bash
./mvnw test
```

> ⚠️ Les tests E2E (Exercice 5) nécessitent Docker.
> Pour les exclure : `./mvnw test -Dtest='!EmployeApiE2ETest'`
