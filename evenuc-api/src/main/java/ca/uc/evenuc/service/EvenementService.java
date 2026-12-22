package ca.uc.evenuc.service;

import ca.uc.evenuc.dto.CategorieDto;
import ca.uc.evenuc.dto.EvenementDto;
import ca.uc.evenuc.dto.EvenementRequest;
import ca.uc.evenuc.entity.Categorie;
import ca.uc.evenuc.entity.Evenement;
import ca.uc.evenuc.entity.Inscription;
import ca.uc.evenuc.entity.StatutEvenement;
import ca.uc.evenuc.entity.StatutInscription;
import ca.uc.evenuc.exception.ApiException;
import ca.uc.evenuc.repository.CategorieRepository;
import ca.uc.evenuc.repository.EvenementRepository;
import ca.uc.evenuc.repository.InscriptionRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Regles d'affaires des evenements. */
@Service
public class EvenementService {

    /** Statuts qui occupent une place (R1 et R7). */
    public static final List<StatutInscription> OCCUPENT_UNE_PLACE =
            List.of(StatutInscription.CONFIRMEE, StatutInscription.PRESENT);

    /** Statuts "actifs" annules automatiquement quand l'evenement est annule (R5). */
    private static final List<StatutInscription> ACTIVES =
            List.of(StatutInscription.EN_ATTENTE, StatutInscription.CONFIRMEE);

    private final EvenementRepository evenementRepository;
    private final CategorieRepository categorieRepository;
    private final InscriptionRepository inscriptionRepository;
    private final AuthService authService;

    public EvenementService(EvenementRepository evenementRepository, CategorieRepository categorieRepository,
                            InscriptionRepository inscriptionRepository, AuthService authService) {
        this.evenementRepository = evenementRepository;
        this.categorieRepository = categorieRepository;
        this.inscriptionRepository = inscriptionRepository;
        this.authService = authService;
    }

    // ---------- Lecture (public) ----------

    public List<CategorieDto> categories() {
        return categorieRepository.findAllByOrderByNomAsc().stream()
                .map(c -> new CategorieDto(c.getId(), c.getNom()))
                .toList();
    }

    /** Evenements PUBLIE a venir, filtres par categorie et/ou mot-cle. */
    @Transactional(readOnly = true)
    public List<EvenementDto> lister(Long categorieId, String recherche) {
        String motCle = (recherche == null) ? "" : recherche.trim().toLowerCase();

        return evenementRepository
                .findByStatutAndDateDebutAfterOrderByDateDebutAsc(StatutEvenement.PUBLIE, LocalDateTime.now())
                .stream()
                .filter(e -> categorieId == null || e.getCategorie().getId().equals(categorieId))
                .filter(e -> motCle.isEmpty() || contient(e, motCle))
                .map(this::versDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public EvenementDto detail(Long id) {
        return versDto(trouver(id));
    }

    @Transactional(readOnly = true)
    public List<EvenementDto> mesEvenements(Long organisateurId) {
        return evenementRepository.findByOrganisateurIdOrderByDateDebutDesc(organisateurId).stream()
                .map(this::versDto)
                .toList();
    }

    // ---------- Ecriture (ORGANISATEUR) ----------

    @Transactional
    public EvenementDto creer(Long organisateurId, EvenementRequest req) {
        verifierDates(req);
        Evenement e = new Evenement();
        e.setOrganisateur(authService.trouverUtilisateur(organisateurId));
        e.setStatut(StatutEvenement.PUBLIE);
        remplir(e, req);
        return versDto(evenementRepository.save(e));
    }

    @Transactional
    public EvenementDto modifier(Long organisateurId, Long id, EvenementRequest req) {
        Evenement e = trouver(id);
        verifierProprietaire(e, organisateurId); // R6
        if (e.getStatut() != StatutEvenement.PUBLIE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Seul un événement publié peut être modifié");
        }
        verifierDates(req);

        long occupees = placesOccupees(e);
        if (req.capacite() < occupees) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "La capacité ne peut pas être inférieure au nombre de places confirmées (" + occupees + ")");
        }
        remplir(e, req);
        return versDto(evenementRepository.save(e));
    }

    /** R5 : l'evenement passe a ANNULE et ses inscriptions actives a ANNULEE, en une seule transaction. */
    @Transactional
    public EvenementDto annuler(Long organisateurId, Long id) {
        Evenement e = trouver(id);
        verifierProprietaire(e, organisateurId); // R6
        if (e.getStatut() != StatutEvenement.PUBLIE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cet événement est déjà annulé ou terminé");
        }
        e.setStatut(StatutEvenement.ANNULE);

        List<Inscription> actives = inscriptionRepository.findByEvenementIdAndStatutIn(e.getId(), ACTIVES);
        for (Inscription i : actives) {
            i.setStatut(StatutInscription.ANNULEE);
        }
        inscriptionRepository.saveAll(actives);
        return versDto(evenementRepository.save(e));
    }

    /** Suppression permise seulement s'il n'y a aucune inscription (sinon 409). */
    @Transactional
    public void supprimer(Long organisateurId, Long id) {
        Evenement e = trouver(id);
        verifierProprietaire(e, organisateurId); // R6
        if (inscriptionRepository.countByEvenementId(id) > 0) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Impossible de supprimer : cet événement a des inscriptions. Annulez-le plutôt.");
        }
        evenementRepository.delete(e);
    }

    // ---------- Outils utilises aussi par InscriptionService ----------

    public Evenement trouver(Long id) {
        return evenementRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Événement introuvable"));
    }

    /** R6 : un organisateur ne gere que SES evenements. */
    public void verifierProprietaire(Evenement e, Long organisateurId) {
        if (!e.getOrganisateur().getId().equals(organisateurId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Vous n'êtes pas l'organisateur de cet événement");
        }
    }

    public long placesOccupees(Evenement e) {
        return inscriptionRepository.countByEvenementIdAndStatutIn(e.getId(), OCCUPENT_UNE_PLACE);
    }

    /** R7 : placesRestantes est toujours calcule par le serveur. */
    public EvenementDto versDto(Evenement e) {
        long occupees = placesOccupees(e);
        long restantes = Math.max(0, e.getCapacite() - occupees);
        return new EvenementDto(
                e.getId(), e.getTitre(), e.getDescription(), e.getLieu(),
                e.getDateDebut(), e.getDateFin(), e.getCapacite(),
                occupees, restantes, e.getStatut().name(),
                e.getCategorie().getId(), e.getCategorie().getNom(),
                e.getOrganisateur().getId(), e.getOrganisateur().getNom());
    }

    // ---------- Methodes privees ----------

    private void verifierDates(EvenementRequest req) {
        if (!req.dateFin().isAfter(req.dateDebut())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La date de fin doit être après la date de début");
        }
    }

    private void remplir(Evenement e, EvenementRequest req) {
        Categorie categorie = categorieRepository.findById(req.categorieId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Catégorie introuvable"));
        e.setTitre(req.titre().trim());
        e.setDescription(req.description());
        e.setLieu(req.lieu().trim());
        e.setDateDebut(req.dateDebut());
        e.setDateFin(req.dateFin());
        e.setCapacite(req.capacite());
        e.setCategorie(categorie);
    }

    private boolean contient(Evenement e, String motCle) {
        return e.getTitre().toLowerCase().contains(motCle)
                || (e.getDescription() != null && e.getDescription().toLowerCase().contains(motCle))
                || e.getLieu().toLowerCase().contains(motCle);
    }
}
