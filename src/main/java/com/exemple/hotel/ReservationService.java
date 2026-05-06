package com.exemple.hotel;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

public class ReservationService {

    public double calculerPrixTotal(double prixParNuit, int nombreNuits) {
        if (prixParNuit < 0) {
            throw new IllegalArgumentException("Le prix par nuit ne peut pas être négatif");
        }
        if (nombreNuits <= 0) {
            throw new IllegalArgumentException("Le nombre de nuits doit être positif");
        }

        double total = prixParNuit * nombreNuits;

        if (nombreNuits >= 7) {
            total = total * 0.9;
        }

        return total;
    }

    public boolean verifierDisponibilite(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new IllegalArgumentException("Les dates ne peuvent pas être nulles");
        }

        if (debut.isAfter(fin)) {
            throw new IllegalArgumentException("La date début doit être avant la date fin");
        }

        return true;
    }

    public String genererCodeConfirmation() {
        int numero = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return String.format("HOTEL-%06d", numero);
    }
}
