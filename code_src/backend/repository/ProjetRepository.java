package ma.ensias.livrables.repository;

import ma.ensias.livrables.domain.Projet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjetRepository extends JpaRepository<Projet, String> {

    List<Projet> findByEncadrantId(String encadrantId);

    List<Projet> findByPromotionId(String promotionId);
}
