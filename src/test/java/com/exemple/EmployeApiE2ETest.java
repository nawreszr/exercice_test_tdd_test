package com.exemple;

import com.exemple.controller.EmployeDTO;
import com.exemple.employe.Employe;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class EmployeApiE2ETest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    // ==================== Étape 2 : Créer et récupérer ====================

    @Test
    @DisplayName("E2E - Créer un employé puis le récupérer par son ID")
    void creerPuisRecupererEmploye_devraitReussir() {
        // Création
        EmployeDTO nouvelEmploye = new EmployeDTO("Karim Ben Ali", "Commercial", 3800.0);

        ResponseEntity<Employe> postResponse = restTemplate.postForEntity(
                "/api/employes",
                nouvelEmploye,
                Employe.class
        );

        assertThat(postResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(postResponse.getBody()).isNotNull();

        Long idGenere = postResponse.getBody().getId();
        assertThat(idGenere).isNotNull();

        // Récupération
        ResponseEntity<Employe> getResponse = restTemplate.getForEntity(
                "/api/employes/" + idGenere,
                Employe.class
        );

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody().getNom()).isEqualTo("Karim Ben Ali");
    }

    // ==================== Étape 3 : Suppression ====================

    @Test
    @DisplayName("E2E - Créer un employé, le supprimer, puis vérifier qu'il n'existe plus")
    void creerPuisSupprimerPuisVerifier404_devraitReussir() {
        // 1. CRÉATION
        EmployeDTO nouvelEmploye = new EmployeDTO("Sofia El Mansouri", "RH", 4200.0);

        ResponseEntity<Employe> postResponse = restTemplate.postForEntity(
                "/api/employes",
                nouvelEmploye,
                Employe.class
        );

        assertThat(postResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long idGenere = postResponse.getBody().getId();
        assertThat(idGenere).isNotNull();

        // 2. SUPPRESSION
        restTemplate.delete("/api/employes/" + idGenere);

        // 3. VÉRIFICATION QUE L'EMPLOYÉ N'EXISTE PLUS
        ResponseEntity<Employe> getResponse = restTemplate.getForEntity(
                "/api/employes/" + idGenere,
                Employe.class
        );

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}