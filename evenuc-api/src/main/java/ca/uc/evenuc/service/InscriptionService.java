package ca.uc.evenuc.service;

import ca.uc.evenuc.dto.InscriptionDto;
import ca.uc.evenuc.entity.Evenement;
import ca.uc.evenuc.entity.Inscription;
import ca.uc.evenuc.entity.Role;
import ca.uc.evenuc.entity.StatutEvenement;
import ca.uc.evenuc.entity.StatutInscription;
import ca.uc.evenuc.entity.Utilisateur;
import ca.uc.evenuc.exception.ApiException;
import ca.uc.evenuc.repository.InscriptionRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Regles d'affaires des inscriptions (R1 a R6). */
@Service
public class InscriptionService {

    /**
     * R4 : les SEULES transitions permises (les fleches du diagramme).
     * Toute autre transition est refusee avec 400.
     */
    private static final Map<StatutInscription, Set<StatutInscription>> TRANSITIONS = Map.of(
            StatutInscription.EN_ATTENTE, Set.of(StatutInscription.CONFIRMEE, StatutInscription.REFUSEE,
                                                 StatutInscription.ANNULEE),
            StatutInscription.CONFIRMEE,  Set.of(StatutInscription.ANNULEE, StatutInscription.PRESENT,
                                                 StatutInscription.ABSENT),
            StatutInscription.REFUSEE,    Set.of(),
            StatutInscription.ANNULEE,    Set.of(),
            StatutInscription.PRESENT,    Set.of(),
            StatutInscription.ABSENT,     Set.of());

    /** Ce que chaque role a le droit de faire. */
    private static final Set<StatutInscription> ACTIONS_ETUDIANT = Set.of(StatutInscription.ANNULEE);
    private static final Set<StatutInscription> ACTIONS_ORGANISATEUR = Set.of(
            StatutInscription.CONFIRMEE, StatutInscription.REFUSEE,
            StatutInscription.PRESENT, StatutInscription.ABSENT);

    private final InscriptionRepository inscriptionRepository;
    private final EvenementService evenementService;
    private final AuthService authService;

    public InscriptionService(InscriptionRepository inscriptionRepository, EvenementService evenementService,
                              AuthService authService) {
        this.inscriptionRepository = inscriptionRepository;
        this.evenementService = evenementService;
        this.authService = authService;
    }

    /** Un etudiant demande une place : l'inscription commence EN_ATTENTE. */
    @Transactional
    public InscriptionDto demander(Long etudiantId, Long evenementId) {
        Evenement e = evenementService.trouver(evenementId);

        // R3 : evenement annule, termine ou deja commence -> 400
        if (e.getStatut() != StatutEvenement.PUBLIE) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Impossible de s'inscrire : l'événement est annulé ou terminé");
        }
        if (!e.getDateDebut().isAfter(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Impossible de s'inscrire : l'événement est déjà commencé");
        }
        // R2 : une seule inscription par etudiant et par evenement -> 409
        if (inscriptionRepository.existsByEtudiantIdAndEvenementId(etudiantId, evenementId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Vous êtes déjà inscrit à cet événement");
        }

        Inscription i = new Inscription();
        i.setEtudiant(authService.trouverUtilisateur(etudiantId));
        i.setEvenement(e);
        i.setStatut(StatutInscription.EN_ATTENTE);
        i.setDateDemande(LocalDateTime.now());
        return versDto(inscriptionRepository.save(i));
    }

    /** Liste des inscrits d'un evenement (seulement pour son organisateur : R6). */
    @Transactional(readOnly = true)
    public List<InscriptionDto> inscritsDe(Long organisateurId, Long evenementId) {
        Evenement e = evenementService.trouver(evenementId);
        evenementService.verifierProprietaire(e, organisateurId);
        return inscriptionRepository.findByEvenementIdOrderByDateDemandeAsc(evenementId).stream()
                .map(this::versDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InscriptionDto> mesInscriptions(Long etudiantId) {
        return inscriptionRepository.findByEtudiantIdOrderByDateDemandeDesc(etudiantId).stream()
                .map(this::versDto)
                .toList();
    }

    /** Changer le statut d'une inscription. Toute la logique est ici, pas dans le controleur (R4). */
    @Transactional
    public InscriptionDto changerStatut(Long utilisateurId, Long inscriptionId, StatutInscription nouveau) {
        Inscription i = inscriptionRepository.findById(inscriptionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Inscription introuvable"));
        Evenement e = i.getEvenement();
        Utilisateur u = authService.trouverUtilisateur(utilisateurId);

        // R6 : propriete -> 403
        if (u.getRole() == Role.ORGANISATEUR) {
            evenementService.verifierProprietaire(e, u.getId());
            if (!ACTIONS_ORGANISATEUR.contains(nouveau)) {
                throw new ApiException(HttpStatus.FORBIDDEN,
                        "Un organisateur peut seulement confirmer, refuser ou marquer présent/absent");
            }
        } else {
            if (!i.getEtudiant().getId().equals(u.getId())) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Cette inscription ne vous appartient pas");
            }
            if (!ACTIONS_ETUDIANT.contains(nouveau)) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Un étudiant peut seulement annuler son inscription");
            }
        }

        // R4 : transition permise ? -> sinon 400
        if (!TRANSITIONS.get(i.getStatut()).contains(nouveau)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Transition non permise : " + i.getStatut() + " → " + nouveau);
        }

        if (e.getStatut() == StatutEvenement.ANNULE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "L'événement est annulé");
        }

        // L'etudiant ne peut plus annuler une fois l'evenement commence
        if (nouveau == StatutInscription.ANNULEE && !e.getDateDebut().isAfter(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Impossible d'annuler : l'événement est déjà commencé");
        }

        // R1 : capacite -> 409
        if (nouveau == StatutInscription.CONFIRMEE && evenementService.placesOccupees(e) >= e.getCapacite()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Événement complet : impossible de confirmer (capacité de " + e.getCapacite() + " atteinte)");
        }

        i.setStatut(nouveau);
        return versDto(inscriptionRepository.save(i));
    }

    private InscriptionDto versDto(Inscription i) {
        Utilisateur etu = i.getEtudiant();
        return new InscriptionDto(i.getId(), i.getStatut().name(), i.getDateDemande(),
                etu.getId(), etu.getNom(), etu.getCourriel(),
                evenementService.versDto(i.getEvenement()));
    }
}
