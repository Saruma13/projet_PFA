package ma.ensias.livrables.repository;

import ma.ensias.livrables.domain.LivrableAttendu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LivrableAttenduRepository extends JpaRepository<LivrableAttendu, String> {

    List<LivrableAttendu> findByProjetId(String projetId);
}
