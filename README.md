# 🚀 Tests d'Applications Spring Boot - Workshop Complet

## 📋 Description
Projet de formation couvrant 7 exercices de tests Spring Boot, du unitaire à la sécurité.

## 📚 Exercices

| # | Exercice | Technologies |
|---|----------|--------------|
| 1 | Tests Unitaires | JUnit 5, AssertJ, TDD |
| 2 | Isolation | Mockito, @Mock, @InjectMocks |
| 3 | Tests Repository | @DataJpaTest, H2 |
| 4 | Tests Contrôleur | @WebMvcTest, MockMvc |
| 5 | Tests E2E | Testcontainers, PostgreSQL |
| 6 | Performance | Gatling, SLOs |
| 7 | Sécurité | OWASP, SpotBugs, ZAP |

## 🛠️ Technologies
- Java 17
- Spring Boot 3.1.5
- JUnit 5 / Mockito / AssertJ
- Testcontainers / Gatling
- OWASP / SpotBugs / ZAP

## 🚀 Commandes Rapides

```bash
# Lancer l'application
mvn spring-boot:run

# Tests unitaires
mvn test

# Tests de performance
mvn gatling:test

# Analyse sécurité
mvn dependency-check:check
mvn spotbugs:check

Structure
src/main/java/com/exemple/
├── Application.java
├── hotel/          # Exercice 1
├── facturation/    # Exercice 2
├── employe/        # Exercices 3 & 5
└── controller/     # Exercices 4 & 6

Prérequis
Docker (Testcontainers + ZAP)

Java 17

Maven 3.9+

📈 Résultats Attendus
✅ 30+ tests passants

✅ Couverture > 80%

✅ 0 vulnérabilités critiques