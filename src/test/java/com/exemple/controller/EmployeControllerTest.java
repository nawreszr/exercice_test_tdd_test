package com.exemple.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeController.class)  // Teste uniquement le contrôleur
class EmployeControllerTest {

    @Autowired
    private MockMvc mockMvc;  // Simule les requêtes HTTP

    @Autowired
    private ObjectMapper objectMapper;  // Convertit Java <-> JSON

    @MockBean
    private EmployeService employeService;  // Mock du service

    // ==================== Étape 2 : TEST GET /api/employes ====================

    @Test
    @DisplayName("GET /api/employes - doit retourner la liste des employés avec status 200")
    void listerTous_devraitRetournerListeEmployes() throws Exception {
        // GIVEN - Préparation des données
        Employe employe1 = new Employe(1L, "Salah", "Informatique", 3500.0);
        Employe employe2 = new Employe(2L, "Amar", "Informatique", 4200.0);
        List<Employe> employes = Arrays.asList(employe1, employe2);

        // Stub : quand on appelle findAll(), retourner la liste
        when(employeService.findAll()).thenReturn(employes);

        // WHEN & THEN - Exécution et vérifications
        mockMvc.perform(get("/api/employes")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())  // Vérifie status 200
                .andExpect(jsonPath("$").isArray())  // Vérifie que c'est un tableau
                .andExpect(jsonPath("$.length()").value(2))  // Vérifie la taille
                .andExpect(jsonPath("$[0].nom").value("Salah"))  // Vérifie le nom du premier
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].nom").value("Amar"));

        // Vérifie que le service a bien été appelé une fois
        verify(employeService, times(1)).findAll();
    }

    // ==================== Étape 3 : TEST GET /api/employes/{id} - CAS 404 ====================

    @Test
    @DisplayName("GET /api/employes/{id} - id inexistant doit retourner 404")
    void trouverParId_idInexistant_devraitRetourner404() throws Exception {
        // GIVEN - id = 99 n'existe pas
        Long idInexistant = 99L;

        // Stub : quand on appelle findById(99), lever l'exception
        when(employeService.findById(idInexistant))
                .thenThrow(new EmployeNotFoundException(idInexistant));

        // WHEN & THEN
        mockMvc.perform(get("/api/employes/{id}", idInexistant)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())  // Vérifie status 404
                .andExpect(content().string("Employé non trouvé avec l'id : 99"));  // Vérifie message

        // Vérifie que le service a bien été appelé
        verify(employeService, times(1)).findById(idInexistant);
    }

    // ==================== Test GET /api/employes/{id} - CAS 200 ====================

    @Test
    @DisplayName("GET /api/employes/{id} - id existant doit retourner l'employé avec status 200")
    void trouverParId_idExistant_devraitRetournerEmploye() throws Exception {
        // GIVEN
        Long idExistant = 1L;
        Employe employe = new Employe(idExistant, "Salah", "Informatique", 3500.0);

        // Stub : quand on appelle findById(1), retourner l'employé
        when(employeService.findById(idExistant)).thenReturn(employe);

        // WHEN & THEN
        mockMvc.perform(get("/api/employes/{id}", idExistant)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Salah"))
                .andExpect(jsonPath("$.departement").value("Informatique"))
                .andExpect(jsonPath("$.salaire").value(3500.0));

        verify(employeService, times(1)).findById(idExistant);
    }

    // ==================== Étape 4 : TEST POST avec corps invalide ====================

    @Test
    @DisplayName("POST /api/employes - JSON avec nom vide et salaire négatif doit retourner 400")
    void creer_corpsInvalide_devraitRetourner400() throws Exception {
        // GIVEN - JSON invalide (nom vide, salaire négatif)
        String jsonInvalide = """
            {
                "nom": "",
                "departement": "Informatique",
                "salaire": -500
            }
            """;

        // WHEN & THEN
        mockMvc.perform(post("/api/employes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalide))
                .andExpect(status().isBadRequest());  // Vérifie status 400

        // Vérification CRUCIALE : le service n'a JAMAIS été appelé
        verify(employeService, never()).create(any(EmployeDTO.class));
    }

    @Test
    @DisplayName("POST /api/employes - JSON avec nom null doit retourner 400")
    void creer_nomNull_devraitRetourner400() throws Exception {
        // GIVEN - JSON avec nom null
        String jsonInvalide = """
            {
                "nom": null,
                "departement": "RH",
                "salaire": 3000
            }
            """;

        mockMvc.perform(post("/api/employes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalide))
                .andExpect(status().isBadRequest());

        verify(employeService, never()).create(any(EmployeDTO.class));
    }

    @Test
    @DisplayName("POST /api/employes - JSON avec salaire = 0 doit retourner 400")
    void creer_salaireZero_devraitRetourner400() throws Exception {
        // GIVEN - Salaire = 0 (doit être > 0)
        String jsonInvalide = """
            {
                "nom": "Test",
                "departement": "IT",
                "salaire": 0
            }
            """;

        mockMvc.perform(post("/api/employes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalide))
                .andExpect(status().isBadRequest());

        verify(employeService, never()).create(any(EmployeDTO.class));
    }

    // ==================== Test POST avec corps valide ====================

    @Test
    @DisplayName("POST /api/employes - JSON valide doit créer l'employé et retourner 201")
    void creer_corpsValide_devraitRetourner201() throws Exception {
        // GIVEN - JSON valide
        EmployeDTO dto = new EmployeDTO("NouvelEmploye", "Marketing", 5000.0);
        Employe employeCree = new Employe(10L, "NouvelEmploye", "Marketing", 5000.0);

        String jsonValide = """
            {
                "nom": "NouvelEmploye",
                "departement": "Marketing",
                "salaire": 5000
            }
            """;

        // Stub
        when(employeService.create(any(EmployeDTO.class))).thenReturn(employeCree);

        // WHEN & THEN
        mockMvc.perform(post("/api/employes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValide))
                .andExpect(status().isCreated())  // Status 201
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.nom").value("NouvelEmploye"))
                .andExpect(jsonPath("$.departement").value("Marketing"))
                .andExpect(jsonPath("$.salaire").value(5000));

        // Vérifie que le service a été appelé UNE FOIS
        verify(employeService, times(1)).create(any(EmployeDTO.class));
    }

    // ==================== Test supplémentaire : Vérification des erreurs de validation ====================

    @Test
    @DisplayName("POST /api/employes - département manquant doit retourner 400")
    void creer_departementManquant_devraitRetourner400() throws Exception {
        // GIVEN - JSON sans département
        String jsonInvalide = """
            {
                "nom": "Test",
                "salaire": 3000
            }
            """;

        mockMvc.perform(post("/api/employes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalide))
                .andExpect(status().isBadRequest());

        verify(employeService, never()).create(any(EmployeDTO.class));
    }
}
