package ca.uc.evenuc.dto;

import java.time.LocalDateTime;

/** Une inscription, avec l'etudiant et l'evenement concernes. */
public record InscriptionDto(
        Long id,
        String statut,
        LocalDateTime dateDemande,
        Long etudiantId,
        String etudiantNom,
        String etudiantCourriel,
        EvenementDto evenement) {
}
