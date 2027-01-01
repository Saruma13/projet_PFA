package ma.ensias.livrables.repository;

import ma.ensias.livrables.domain.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromotionRepository extends JpaRepository<Promotion, String> {
}
