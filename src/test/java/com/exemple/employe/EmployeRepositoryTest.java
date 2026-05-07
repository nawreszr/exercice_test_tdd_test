package com.exemple.employe;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest  // ← Active les tests JPA avec base H2 en mémoire
class EmployeRepositoryTest {

    @Autowired
    private EmployeRepository employeRepository;

    @Autowired
    private TestEntityManager entityManager;  // Alternative pour les tests

    @BeforeEach
    void setUp() {
        // Étape 1 : Initialisation des données
        // On insère 3 employés via repository.save()

        Employe salah = new Employe("Salah", "Informatique", 3500.0);
        Employe eya = new Employe("Eya", "RH", 2800.0);
        Employe amar = new Employe("Amar", "Informatique", 4200.0);

        employeRepository.save(salah);
        employeRepository.save(eya);
        employeRepository.save(amar);

        // On vide le cache de persistence pour être sûr que les requêtes
        // vont réellement chercher en base de données
        employeRepository.flush();
    }

    @Test
    @DisplayName("Étape 2 - findByDepartement doit retourner les employés du département Informatique")
    void findByDepartement_rechercheInformatique_devraitRetournerSalahEtAmar() {
        // WHEN : On recherche les employés du département "Informatique"
        List<Employe> employes = employeRepository.findByDepartement("Informatique");

        // THEN : Vérifications avec AssertJ
        assertThat(employes)
                .hasSize(2)  // Exactement 2 employés
                .extracting(Employe::getNom)  // On extrait les noms
                .containsExactlyInAnyOrder("Salah", "Amar");  // Les deux noms (ordre quelconque)
    }

    @Test
    @DisplayName("Étape 2 bis - findByDepartement doit retourner Eya pour RH")
    void findByDepartement_rechercheRH_devraitRetournerEya() {
        // WHEN
        List<Employe> employes = employeRepository.findByDepartement("RH");

        // THEN
        assertThat(employes)
                .hasSize(1)
                .first()
                .extracting(Employe::getNom)
                .isEqualTo("Eya");
    }

    @Test
    @DisplayName("Étape 3 - findBySalaireSuperieurA avec seuil 3000 doit retourner Salah et Amar")
    void findBySalaireSuperieurA_seuil3000_devraitRetournerSalahEtAmar() {
        // WHEN : On recherche les employés avec salaire > 3000€
        List<Employe> employes = employeRepository.findBySalaireSuperieurA(3000.0);

        // THEN
        assertThat(employes)
                .hasSize(2)  // Salah (3500) et Amar (4200) → 2 employés
                .extracting(Employe::getNom)
                .containsExactlyInAnyOrder("Salah", "Amar");

        // Vérification supplémentaire : Eya n'est PAS dans la liste
        assertThat(employes)
                .extracting(Employe::getNom)
                .doesNotContain("Eya");
    }

    @Test
    @DisplayName("Étape 3 bis - findBySalaireSuperieurA avec seuil 4000 doit retourner seulement Amar")
    void findBySalaireSuperieurA_seuil4000_devraitRetournerSeulementAmar() {
        // WHEN
        List<Employe> employes = employeRepository.findBySalaireSuperieurA(4000.0);

        // THEN
        assertThat(employes)
                .hasSize(1)
                .extracting(Employe::getNom)
                .containsExactly("Amar");  // Seul Amar a 4200€
    }

    @Test
    @DisplayName("Étape 3 ter - findBySalaireSuperieurA avec seuil 5000 doit retourner liste vide")
    void findBySalaireSuperieurA_seuil5000_devraitRetournerListeVide() {
        // WHEN
        List<Employe> employes = employeRepository.findBySalaireSuperieurA(5000.0);

        // THEN
        assertThat(employes).isEmpty();  // Aucun employé gagne plus de 5000€
    }

    @Test
    @DisplayName("Étape 4 - findByDepartement avec département inexistant retourne liste vide")
    void findByDepartement_departementInexistant_devraitRetournerListeVide() {
        // WHEN : On recherche un département qui n'existe pas
        List<Employe> employes = employeRepository.findByDepartement("Comptabilité");

        // THEN : La liste doit être vide (pas null, une liste vide)
        assertThat(employes).isEmpty();

        // Vérification alternative avec plus d'assertions
        assertThat(employes)
                .isNotNull()
                .isEmpty();
    }

    @Test
    @DisplayName("Vérification que tous les employés ont bien été sauvegardés")
    void setUp_devraitAvoirCreeTroisEmployes() {
        // WHEN
        List<Employe> tousLesEmployes = employeRepository.findAll();

        // THEN
        assertThat(tousLesEmployes)
                .hasSize(3)
                .extracting(Employe::getNom)
                .containsExactlyInAnyOrder("Salah", "Eya", "Amar");

        // Vérification des salaires
        assertThat(tousLesEmployes)
                .extracting(Employe::getSalaire)
                .containsExactlyInAnyOrder(3500.0, 2800.0, 4200.0);
    }
}