package ma.ensias.livrables.repository;

import ma.ensias.livrables.domain.JournalActivite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JournalActiviteRepository extends JpaRepository<JournalActivite, String> {

    List<JournalActivite> findByUtilisateurIdOrderByDateDesc(String utilisateurId);

    /** Les 300 dernieres actions, de la plus recente a la plus ancienne. */
    List<JournalActivite> findTop300ByOrderByDateDesc();
}
