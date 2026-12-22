package ca.uc.evenuc.dto;

/** Reponse de la connexion : le jeton JWT et les infos utiles a l'application. */
public record ConnexionResponse(String token, String type, String nom, String role) {
}
