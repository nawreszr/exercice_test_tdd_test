package com.exemple.hotel;

import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;
import java.time.LocalDate;

class ReservationServiceTest {

    ReservationService service;

    @BeforeEach
    void setUp() {
        service = new ReservationService();
    }

    @Test
    @DisplayName("Séjour de 3 nuits à 100€/nuit → 300€")
    void calculerPrixTotal_sejourCourt_devraitAppliquerPrixPlein() {
        double resultat = service.calculerPrixTotal(100.0, 3);
        assertThat(resultat).isEqualTo(300.0);
    }

    @Test
    @DisplayName("Séjour de 7 nuits à 100€/nuit → 630€")
    void calculerPrixTotal_sejourLong_devraitAppliquerRemise() {
        double resultat = service.calculerPrixTotal(100.0, 7);
        assertThat(resultat).isEqualTo(630.0);
    }

    @Test
    @DisplayName("Prix par nuit négatif → IllegalArgumentException")
    void calculerPrixTotal_prixNegatif_devraitLeverException() {
        assertThatThrownBy(() -> service.calculerPrixTotal(-50.0, 3))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Vérification disponibilité avec dates valides")
    void verifierDisponibilite_datesValides_devraitRetournerBooleen() {
        LocalDate debut = LocalDate.of(2024, 12, 1);
        LocalDate fin = LocalDate.of(2024, 12, 5);

        boolean resultat = service.verifierDisponibilite(debut, fin);

        assertThat(resultat).isTrue();
    }

    @Test
    @DisplayName("Vérification disponibilité avec date début null → exception")
    void verifierDisponibilite_dateDebutNull_devraitLeverException() {
        assertThatThrownBy(() -> service.verifierDisponibilite(null, LocalDate.now()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Vérification disponibilité avec date fin null → exception")
    void verifierDisponibilite_dateFinNull_devraitLeverException() {
        assertThatThrownBy(() -> service.verifierDisponibilite(LocalDate.now(), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Code confirmation commence par 'HOTEL-' et fait 12 caractères")
    void genererCodeConfirmation_devraitRespecterFormat() {
        String code = service.genererCodeConfirmation();

        assertThat(code)
                .startsWith("HOTEL-")
                .hasSize(12)
                .matches("HOTEL-\\d{6}");
    }
}