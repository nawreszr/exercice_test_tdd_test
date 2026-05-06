package com.exemple.facturation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FacturationServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private FacturationService facturationService;

    @Test
    @DisplayName("Étape 2 & 3 - Cas nominal : générer facture pour client existant")
    void genererFacture_clientExistant_devraitRetournerFactureEtEnvoyerNotification() {
        // GIVEN
        Long clientId = 1L;
        double montant = 250.0;
        Client client = new Client(1L, "Jean Dupont", "contact@acme.com");

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client));

        // WHEN
        Facture facture = facturationService.genererFacture(clientId, montant);

        // THEN - Étape 2
        assertThat(facture).isNotNull();
        assertThat(facture.getMontant()).isEqualTo(250.0);

        // Vérification interactions - Étape 3
        verify(notificationService, times(1)).envoyerEmail(
                "contact@acme.com",
                "Votre facture : 250.0€"
        );
    }

    @Test
    @DisplayName("Étape 4 - Cas d'erreur : client inexistant doit lever exception")
    void genererFacture_clientInexistant_devraitLeverException() {
        // GIVEN
        Long clientId = 99L;
        double montant = 100.0;

        when(clientRepository.findById(clientId)).thenReturn(Optional.empty());

        // WHEN & THEN
        assertThatThrownBy(() -> facturationService.genererFacture(clientId, montant))
                .isInstanceOf(ClientNotFoundException.class)
                .hasMessage("Client introuvable : 99");

        // Vérification que l'email n'a jamais été envoyé
        verify(notificationService, never()).envoyerEmail(anyString(), anyString());
    }
}