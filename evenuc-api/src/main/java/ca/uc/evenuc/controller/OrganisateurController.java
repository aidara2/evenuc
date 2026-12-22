package ca.uc.evenuc.controller;

import ca.uc.evenuc.dto.EvenementDto;
import ca.uc.evenuc.service.EvenementService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrganisateurController {

    private final EvenementService evenementService;

    public OrganisateurController(EvenementService evenementService) {
        this.evenementService = evenementService;
    }

    @GetMapping("/api/organisateur/evenements")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    public List<EvenementDto> mesEvenements(@AuthenticationPrincipal Long idUtilisateur) {
        return evenementService.mesEvenements(idUtilisateur);
    }
}
