package ca.uc.evenuc.dto;

import java.time.LocalDateTime;

/** Un evenement tel qu'envoye a l'application (placesRestantes calcule par le serveur : R7). */
public record EvenementDto(
        Long id,
        String titre,
        String description,
        String lieu,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        Integer capacite,
        long nbConfirmes,
        long placesRestantes,
        String statut,
        Long categorieId,
        String categorie,
        Long organisateurId,
        String organisateur) {
}
