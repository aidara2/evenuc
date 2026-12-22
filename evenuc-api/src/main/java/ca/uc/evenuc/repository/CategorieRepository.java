package ca.uc.evenuc.repository;

import ca.uc.evenuc.entity.Categorie;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    List<Categorie> findAllByOrderByNomAsc();
}
