package ma.ensias.livrables.repository;

import ma.ensias.livrables.domain.SoumissionLivrable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SoumissionLivrableRepository extends JpaRepository<SoumissionLivrable, String> {

    List<SoumissionLivrable> findByEtudiantId(String etudiantId);

    List<SoumissionLivrable> findByLivrableAttenduId(String livrableAttenduId);

    List<SoumissionLivrable> findByLivrableAttenduIdAndEtudiantIdOrderByNumeroVersionAsc(
            String livrableAttenduId, String etudiantId);
}
