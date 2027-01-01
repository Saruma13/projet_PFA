package ma.ensias.livrables.repository;

import ma.ensias.livrables.domain.Commentaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentaireRepository extends JpaRepository<Commentaire, String> {

    List<Commentaire> findBySoumissionId(String soumissionId);
}
