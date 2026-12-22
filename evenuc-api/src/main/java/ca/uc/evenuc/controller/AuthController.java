package ca.uc.evenuc.controller;

import ca.uc.evenuc.dto.ConnexionRequest;
import ca.uc.evenuc.dto.ConnexionResponse;
import ca.uc.evenuc.dto.InscriptionCompteRequest;
import ca.uc.evenuc.dto.UtilisateurDto;
import ca.uc.evenuc.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Routes publiques : creer un compte et se connecter. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurDto inscription(@Valid @RequestBody InscriptionCompteRequest req) {
        return authService.inscrire(req);
    }

    @PostMapping("/connexion")
    public ConnexionResponse connexion(@Valid @RequestBody ConnexionRequest req) {
        return authService.connecter(req);
    }
}
