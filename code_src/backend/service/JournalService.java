package ma.ensias.livrables.service;

import ma.ensias.livrables.domain.JournalActivite;
import ma.ensias.livrables.domain.Utilisateur;
import ma.ensias.livrables.dto.JournalActiviteDto;
import ma.ensias.livrables.repository.JournalActiviteRepository;
import ma.ensias.livrables.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Tracabilite : enregistre les actions realisees sur la plateforme
 * (qui a fait quoi et quand) dans la table JOURNAL_ACTIVITE et permet de
 * les consulter.
 *
 * L'enregistrement est volontairement defensif : un echec de journalisation
 * ne doit jamais interrompre l'action metier de l'utilisateur.
 */
@Service
public class JournalService {

    private static final Logger log = LoggerFactory.getLogger(JournalService.class);

    /** Longueur max de la colonne "action". */
    private static final int ACTION_MAX = 200;

    private final JournalActiviteRepository journalRepository;
    private final UtilisateurRepository utilisateurRepository;

    public JournalService(JournalActiviteRepository journalRepository,
                          UtilisateurRepository utilisateurRepository) {
        this.journalRepository = journalRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    /** Enregistre une action attribuee a un utilisateur (entite). */
    @Transactional
    public void enregistrer(String action, String details, Utilisateur utilisateur) {
        try {
            journalRepository.save(new JournalActivite(tronquer(action), details, utilisateur));
        } catch (Exception e) {
            log.warn("Echec d'enregistrement dans le journal d'activite : {}", e.getMessage());
        }
    }

    /** Enregistre une action attribuee a un utilisateur identifie par email. */
    @Transactional
    public void enregistrerParEmail(String action, String details, String email) {
        Utilisateur utilisateur = (email == null) ? null
                : utilisateurRepository.findByEmailIgnoreCase(email).orElse(null);
        enregistrer(action, details, utilisateur);
    }

    /** Renvoie les dernieres actions enregistrees (les plus recentes d'abord). */
    @Transactional(readOnly = true)
    public List<JournalActiviteDto> historique() {
        return journalRepository.findTop300ByOrderByDateDesc()
                .stream()
                .map(JournalActiviteDto::from)
                .toList();
    }

    private String tronquer(String action) {
        if (action == null) {
            return null;
        }
        return action.length() <= ACTION_MAX ? action : action.substring(0, ACTION_MAX);
    }
}
