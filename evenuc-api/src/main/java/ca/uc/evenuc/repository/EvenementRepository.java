package ca.uc.evenuc.repository;

import ca.uc.evenuc.entity.Evenement;
import ca.uc.evenuc.entity.StatutEvenement;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvenementRepository extends JpaRepository<Evenement, Long> {

    /** Evenements d'un statut donne qui commencent apres une date (ex. : PUBLIE et a venir). */
    List<Evenement> findByStatutAndDateDebutAfterOrderByDateDebutAsc(StatutEvenement statut, LocalDateTime date);

    /** Tous les evenements d'un organisateur. */
    List<Evenement> findByOrganisateurIdOrderByDateDebutDesc(Long organisateurId);
}
