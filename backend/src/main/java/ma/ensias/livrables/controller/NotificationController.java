package ma.ensias.livrables.controller;

import ma.ensias.livrables.domain.Notification;
import ma.ensias.livrables.domain.Utilisateur;
import ma.ensias.livrables.repository.NotificationRepository;
import ma.ensias.livrables.repository.UtilisateurRepository;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

/**
 * Endpoints communs aux notifications, accessibles a tout utilisateur
 * authentifie (ADMIN, ENCADRANT, ETUDIANT).
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final UtilisateurRepository utilisateurRepository;

    public NotificationController(NotificationRepository notificationRepository,
                                  UtilisateurRepository utilisateurRepository) {
        this.notificationRepository = notificationRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    /** Marque toutes les notifications de l'utilisateur connecte comme lues. */
    @PostMapping("/marquer-lues")
    @Transactional
    public Map<String, Object> marquerToutesLues(Authentication auth) {
        Utilisateur u = utilisateurRepository.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Utilisateur introuvable."));

        List<Notification> notifs =
                notificationRepository.findByDestinataireIdOrderByDateEnvoiDesc(u.getId());
        int compte = 0;
        for (Notification n : notifs) {
            if (!n.isEstLue()) {
                n.setEstLue(true);
                compte++;
            }
        }
        notificationRepository.saveAll(notifs);
        return Map.of("marquees", compte);
    }
}
