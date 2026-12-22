package ca.uc.evenuc.repository;

import ca.uc.evenuc.entity.Inscription;
import ca.uc.evenuc.entity.StatutInscription;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    /** R2 : l'etudiant est-il deja inscrit a cet evenement ? */
    boolean existsByEtudiantIdAndEvenementId(Long etudiantId, Long evenementId);

    /** R1 / R7 : nombre d'inscriptions d'un evenement ayant certains statuts. */
    long countByEvenementIdAndStatutIn(Long evenementId, Collection<StatutInscription> statuts);

    long countByEvenementId(Long evenementId);

    List<Inscription> findByEvenementIdOrderByDateDemandeAsc(Long evenementId);

    List<Inscription> findByEvenementIdAndStatutIn(Long evenementId, Collection<StatutInscription> statuts);

    List<Inscription> findByEtudiantIdOrderByDateDemandeDesc(Long etudiantId);
}
