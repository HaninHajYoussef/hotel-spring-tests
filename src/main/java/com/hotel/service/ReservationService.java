package com.hotel.service;

import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.Random;

@Service
public class ReservationService {

    private static final double REMISE_LONG_SEJOUR = 0.10;
    private static final int SEUIL_NUITS_REMISE = 7;

    /**
     * Calcule le prix total d'un séjour.
     * Applique -10% si la durée est >= 7 nuits.
     */
    public double calculerPrixTotal(double prixParNuit, int nombreNuits) {
        if (prixParNuit < 0) {
            throw new IllegalArgumentException("Le prix par nuit ne peut pas être négatif");
        }
        if (nombreNuits <= 0) {
            throw new IllegalArgumentException("Le nombre de nuits doit être positif");
        }

        double total = prixParNuit * nombreNuits;
        if (nombreNuits >= SEUIL_NUITS_REMISE) {
            total = total * (1 - REMISE_LONG_SEJOUR);
        }
        return total;
    }

    /**
     * Vérifie si une chambre est disponible.
     * Lance IllegalArgumentException si les dates sont nulles.
     */
    public boolean verifierDisponibilite(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new IllegalArgumentException("Les dates de début et de fin ne peuvent pas être nulles");
        }
        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début");
        }
        // Simulation : disponible par défaut (en vrai, on interrogerait la BDD)
        return true;
    }

    /**
     * Retourne un code de confirmation au format "HOTEL-XXXXXX" (6 chiffres).
     */
    public String genererCodeConfirmation() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000); // garantit 6 chiffres
        return "HOTEL-" + code;
    }
}
