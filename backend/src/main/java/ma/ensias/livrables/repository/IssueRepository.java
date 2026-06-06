package ma.ensias.livrables.repository;

import ma.ensias.livrables.domain.Issue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IssueRepository extends JpaRepository<Issue, String> {

    List<Issue> findByProjetId(String projetId);

    List<Issue> findByDeclarantId(String declarantId);
}
