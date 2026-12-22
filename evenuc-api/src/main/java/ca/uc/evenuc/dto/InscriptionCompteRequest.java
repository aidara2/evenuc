package ca.uc.evenuc.dto;

import ca.uc.evenuc.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Corps de POST /api/auth/inscription (creation de compte). */
public record InscriptionCompteRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom doit contenir au plus 100 caractères")
        String nom,

        @NotBlank(message = "Le courriel est obligatoire")
        @Email(message = "Le courriel n'est pas valide")
        String courriel,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
        String motDePasse,

        @NotNull(message = "Le rôle est obligatoire (ETUDIANT ou ORGANISATEUR)")
        Role role) {
}
