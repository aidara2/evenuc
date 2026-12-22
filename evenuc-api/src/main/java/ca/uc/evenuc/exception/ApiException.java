package ca.uc.evenuc.exception;

import org.springframework.http.HttpStatus;

/**
 * Erreur "metier" lancee par les services (ex. : 409 doublon, 403 pas proprietaire).
 * Le GlobalExceptionHandler la transforme en reponse JSON {statut, message, horodatage}.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus statut;

    public ApiException(HttpStatus statut, String message) {
        super(message);
        this.statut = statut;
    }

    public HttpStatus getStatut() {
        return statut;
    }
}
