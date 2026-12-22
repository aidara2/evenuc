package ca.uc.evenuc.controller;

import ca.uc.evenuc.dto.InscriptionDto;
import ca.uc.evenuc.dto.StatutRequest;
import ca.uc.evenuc.service.InscriptionService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inscriptions")
public class InscriptionController {

    private final InscriptionService inscriptionService;

    public InscriptionController(InscriptionService inscriptionService) {
        this.inscriptionService = inscriptionService;
    }

    /** PATCH /api/inscriptions/12/statut  avec  {"statut":"CONFIRMEE"} */
    @PatchMapping("/{id}/statut")
    public InscriptionDto changerStatut(@AuthenticationPrincipal Long idUtilisateur, @PathVariable Long id,
                                        @Valid @RequestBody StatutRequest req) {
        return inscriptionService.changerStatut(idUtilisateur, id, req.statut());
    }
}
