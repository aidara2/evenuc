package ca.uc.evenuc.exception;

import ca.uc.evenuc.dto.ErreurDto;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Transforme toutes les erreurs en un format JSON uniforme {statut, message, horodatage}. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ErreurDto> reponse(HttpStatus statut, String message) {
        return ResponseEntity.status(statut).body(new ErreurDto(statut.value(), message));
    }

    /** Erreurs lancees volontairement par les services (R1 a R6...). */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErreurDto> api(ApiException e) {
        return reponse(e.getStatut(), e.getMessage());
    }

    /** @Valid a echoue : on renvoie les messages de chaque champ invalide (400). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurDto> validation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getDefaultMessage())
                .collect(Collectors.joining(" ; "));
        return reponse(HttpStatus.BAD_REQUEST, message);
    }

    /** JSON mal forme ou valeur inconnue (ex. : statut "BIDON") : 400. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurDto> jsonInvalide(HttpMessageNotReadableException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Requête invalide : JSON mal formé ou valeur inconnue");
    }

    /** Ex. : /api/evenements/abc au lieu d'un nombre : 400. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurDto> mauvaisType(MethodArgumentTypeMismatchException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Paramètre invalide : " + e.getName());
    }

    /** @PreAuthorize refuse l'acces (mauvais role) : 403. */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurDto> accesRefuse(AccessDeniedException e) {
        return reponse(HttpStatus.FORBIDDEN, "Accès refusé : votre rôle ne permet pas cette action");
    }

    /** Contrainte de la BD violee (ex. : UNIQUE) : 409. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurDto> conflitBd(DataIntegrityViolationException e) {
        return reponse(HttpStatus.CONFLICT, "Conflit avec les données existantes");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErreurDto> routeInconnue(NoResourceFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, "Route introuvable");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErreurDto> mauvaiseMethode(HttpRequestMethodNotSupportedException e) {
        return reponse(HttpStatus.METHOD_NOT_ALLOWED, "Méthode HTTP non permise sur cette route");
    }

    /** Toute autre erreur imprevue : 500 (le detail est ecrit dans la console de l'API). */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurDto> autre(Exception e) {
        log.error("Erreur inattendue", e);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur");
    }
}
