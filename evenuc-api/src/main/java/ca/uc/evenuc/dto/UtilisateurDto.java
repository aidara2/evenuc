package ca.uc.evenuc.dto;

/** Profil d'un utilisateur (sans le mot de passe !). */
public record UtilisateurDto(Long id, String nom, String courriel, String role) {
}
