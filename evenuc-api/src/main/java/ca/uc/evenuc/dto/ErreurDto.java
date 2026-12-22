package ca.uc.evenuc.dto;

import java.time.LocalDateTime;

/** Format uniforme de toutes les erreurs : {statut, message, horodatage}. */
public record ErreurDto(int statut, String message, LocalDateTime horodatage) {

    public ErreurDto(int statut, String message) {
        this(statut, message, LocalDateTime.now().withNano(0));
    }
}
