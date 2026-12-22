package ca.uc.evenuc.controller;

import ca.uc.evenuc.dto.EvenementDto;
import ca.uc.evenuc.dto.EvenementRequest;
import ca.uc.evenuc.dto.InscriptionDto;
import ca.uc.evenuc.service.EvenementService;
import ca.uc.evenuc.service.InscriptionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Routes des evenements. Le controleur ne contient AUCUNE regle d'affaires :
 * il recoit la requete, appelle le service et renvoie la reponse.
 */
@RestController
@RequestMapping("/api/evenements")
public class EvenementController {

    private final EvenementService evenementService;
    private final InscriptionService inscriptionService;

    public EvenementController(EvenementService evenementService, InscriptionService inscriptionService) {
        this.evenementService = evenementService;
        this.inscriptionService = inscriptionService;
    }

    // ----- Public -----

    /** GET /api/evenements?categorie=1&recherche=ia */
    @GetMapping
    public List<EvenementDto> lister(@RequestParam(required = false) Long categorie,
                                     @RequestParam(required = false) String recherche) {
        return evenementService.lister(categorie, recherche);
    }

    @GetMapping("/{id}")
    public EvenementDto detail(@PathVariable Long id) {
        return evenementService.detail(id);
    }

    // ----- ORGANISATEUR -----

    @PostMapping
    @PreAuthorize("hasRole('ORGANISATEUR')")
    @ResponseStatus(HttpStatus.CREATED)
    public EvenementDto creer(@AuthenticationPrincipal Long idUtilisateur,
                              @Valid @RequestBody EvenementRequest req) {
        return evenementService.creer(idUtilisateur, req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    public EvenementDto modifier(@AuthenticationPrincipal Long idUtilisateur, @PathVariable Long id,
                                 @Valid @RequestBody EvenementRequest req) {
        return evenementService.modifier(idUtilisateur, id, req);
    }

    @PatchMapping("/{id}/annuler")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    public EvenementDto annuler(@AuthenticationPrincipal Long idUtilisateur, @PathVariable Long id) {
        return evenementService.annuler(idUtilisateur, id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@AuthenticationPrincipal Long idUtilisateur, @PathVariable Long id) {
        evenementService.supprimer(idUtilisateur, id);
    }

    @GetMapping("/{id}/inscriptions")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    public List<InscriptionDto> inscrits(@AuthenticationPrincipal Long idUtilisateur, @PathVariable Long id) {
        return inscriptionService.inscritsDe(idUtilisateur, id);
    }

    // ----- ETUDIANT -----

    @PostMapping("/{id}/inscriptions")
    @PreAuthorize("hasRole('ETUDIANT')")
    @ResponseStatus(HttpStatus.CREATED)
    public InscriptionDto sInscrire(@AuthenticationPrincipal Long idUtilisateur, @PathVariable Long id) {
        return inscriptionService.demander(idUtilisateur, id);
    }
}
