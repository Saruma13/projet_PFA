package ma.ensias.livrables.repository;

import ma.ensias.livrables.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, String> {

    List<Notification> findByDestinataireIdOrderByDateEnvoiDesc(String destinataireId);

    long countByDestinataireIdAndEstLueFalse(String destinataireId);
}
