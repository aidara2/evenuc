package ca.uc.evenuc.dto;

import ca.uc.evenuc.entity.StatutInscription;
import jakarta.validation.constraints.NotNull;

/** Corps de PATCH /api/inscriptions/{id}/statut, ex. : {"statut":"CONFIRMEE"}. */
public record StatutRequest(
        @NotNull(message = "Le statut est obligatoire")
        StatutInscription statut) {
}
