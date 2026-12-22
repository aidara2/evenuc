package ca.uc.evenuc.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Corps de POST /api/auth/connexion. */
public record ConnexionRequest(
        @NotBlank(message = "Le courriel est obligatoire")
        @Email(message = "Le courriel n'est pas valide")
        String courriel,

        @NotBlank(message = "Le mot de passe est obligatoire")
        String motDePasse) {
}
