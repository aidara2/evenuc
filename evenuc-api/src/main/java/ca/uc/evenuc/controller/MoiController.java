package ca.uc.evenuc.controller;

import ca.uc.evenuc.dto.InscriptionDto;
import ca.uc.evenuc.dto.UtilisateurDto;
import ca.uc.evenuc.service.AuthService;
import ca.uc.evenuc.service.InscriptionService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Routes de l'utilisateur connecte. @AuthenticationPrincipal = l'id lu dans le jeton JWT. */
@RestController
@RequestMapping("/api/moi")
public class MoiController {

    private final AuthService authService;
    private final InscriptionService inscriptionService;

    public MoiController(AuthService authService, InscriptionService inscriptionService) {
        this.authService = authService;
        this.inscriptionService = inscriptionService;
    }

    @GetMapping
    public UtilisateurDto moi(@AuthenticationPrincipal Long idUtilisateur) {
        return authService.moi(idUtilisateur);
    }

    @GetMapping("/inscriptions")
    @PreAuthorize("hasRole('ETUDIANT')")
    public List<InscriptionDto> mesInscriptions(@AuthenticationPrincipal Long idUtilisateur) {
        return inscriptionService.mesInscriptions(idUtilisateur);
    }
}
