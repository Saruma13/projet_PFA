package ma.ensias.livrables.service;

import ma.ensias.livrables.domain.*;
import ma.ensias.livrables.domain.enums.PrioriteIssue;
import ma.ensias.livrables.domain.enums.StatutIssue;
import ma.ensias.livrables.domain.enums.StatutLivrable;
import ma.ensias.livrables.dto.encadrant.CommentaireDto;
import ma.ensias.livrables.dto.encadrant.IssueDto;
import ma.ensias.livrables.dto.encadrant.NotificationDto;
import ma.ensias.livrables.dto.etudiant.LivrableEtudiantDto;
import ma.ensias.livrables.dto.etudiant.ProjetEtudiantDto;
import ma.ensias.livrables.dto.etudiant.SoumissionEtudiantDto;
import ma.ensias.livrables.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.*;

/**
 * Logique metier de l'espace etudiant : consultation du projet et des
 * livrables attendus, depot de livrables (avec versionnement), suivi des
 * statuts/commentaires, notifications et issues.
 */
@Service
public class EtudiantService {

    private final UtilisateurRepository utilisateurRepository;
    private final ProjetRepository projetRepository;
    private final LivrableAttenduRepository livrableRepository;
    private final SoumissionLivrableRepository soumissionRepository;
    private final CommentaireRepository commentaireRepository;
    private final NotificationRepository notificationRepository;
    private final IssueRepository issueRepository;
    private final StorageService storageService;

    public EtudiantService(UtilisateurRepository utilisateurRepository,
                           ProjetRepository projetRepository,
                           LivrableAttenduRepository livrableRepository,
                           SoumissionLivrableRepository soumissionRepository,
                           CommentaireRepository commentaireRepository,
                           NotificationRepository notificationRepository,
                           IssueRepository issueRepository,
                           StorageService storageService) {
        this.utilisateurRepository = utilisateurRepository;
        this.projetRepository = projetRepository;
        this.livrableRepository = livrableRepository;
        this.soumissionRepository = soumissionRepository;
        this.commentaireRepository = commentaireRepository;
        this.notificationRepository = notificationRepository;
        this.issueRepository = issueRepository;
        this.storageService = storageService;
    }

    private Utilisateur courant(String email) {
        return utilisateurRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Utilisateur introuvable."));
    }

    private Projet projetDeLEtudiant(Utilisateur etu) {
        if (etu.getProjet() == null) {
            throw new ResponseStatusException(NOT_FOUND, "Vous n'etes rattache a aucun projet/groupe.");
        }
        return etu.getProjet();
    }

    /** Le projet (groupe) auquel l'etudiant est rattache. */
    public ProjetEtudiantDto monProjet(String email) {
        return ProjetEtudiantDto.from(projetDeLEtudiant(courant(email)));
    }

    /** Membres du groupe de l'etudiant. */
    public List<String> membresDeMonGroupe(String email) {
        Projet projet = projetDeLEtudiant(courant(email));
        return utilisateurRepository.findByProjetId(projet.getId()).stream()
                .map(u -> u.getPrenom() + " " + u.getNom())
                .collect(Collectors.toList());
    }

    /** Livrables attendus du projet, avec versions deposees et statut courant. */
    public List<LivrableEtudiantDto> mesLivrables(String email) {
        Utilisateur etu = courant(email);
        Projet projet = projetDeLEtudiant(etu);

        List<LivrableEtudiantDto> resultat = new ArrayList<>();
        for (LivrableAttendu l : livrableRepository.findByProjetId(projet.getId())) {
            List<SoumissionEtudiantDto> versions = construireVersions(l.getId(), etu.getId());
            String statutCourant = versions.isEmpty()
                    ? StatutLivrable.EN_ATTENTE.name()
                    : versions.get(versions.size() - 1).statut();
            resultat.add(new LivrableEtudiantDto(
                    l.getId(), l.getNom(), l.getDateLancement(), l.getDateLimite(),
                    l.getTypesFichierAcceptes(), statutCourant, versions));
        }
        return resultat;
    }

    /** Detail d'un livrable precis (delai + versions deposees). */
    public LivrableEtudiantDto detailLivrable(String email, String livrableId) {
        Utilisateur etu = courant(email);
        LivrableAttendu l = livrableAttendu(etu, livrableId);
        List<SoumissionEtudiantDto> versions = construireVersions(l.getId(), etu.getId());
        String statutCourant = versions.isEmpty()
                ? StatutLivrable.EN_ATTENTE.name()
                : versions.get(versions.size() - 1).statut();
        return new LivrableEtudiantDto(
                l.getId(), l.getNom(), l.getDateLancement(), l.getDateLimite(),
                l.getTypesFichierAcceptes(), statutCourant, versions);
    }

    private List<SoumissionEtudiantDto> construireVersions(String livrableId, String etudiantId) {
        return soumissionRepository
                .findByLivrableAttenduIdAndEtudiantIdOrderByNumeroVersionAsc(livrableId, etudiantId)
                .stream()
                .map(s -> {
                    List<CommentaireDto> coms = commentaireRepository.findBySoumissionId(s.getId())
                            .stream().map(CommentaireDto::from).collect(Collectors.toList());
                    return SoumissionEtudiantDto.from(s, coms);
                })
                .collect(Collectors.toList());
    }

    /** Verifie que le livrable appartient bien au projet de l'etudiant. */
    private LivrableAttendu livrableAttendu(Utilisateur etu, String livrableId) {
        Projet projet = projetDeLEtudiant(etu);
        LivrableAttendu l = livrableRepository.findById(livrableId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Livrable introuvable."));
        if (l.getProjet() == null || !l.getProjet().getId().equals(projet.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "Ce livrable ne fait pas partie de votre projet.");
        }
        return l;
    }

    /**
     * Depose un livrable : enregistre le fichier et cree une nouvelle version
     * (numero de version incremente automatiquement).
     */
    @Transactional
    public SoumissionEtudiantDto deposer(String email, String livrableId, MultipartFile fichier,
                                         String commentaireEtudiant) {
        Utilisateur etu = courant(email);
        LivrableAttendu livrable = livrableAttendu(etu, livrableId);

        // Numero de version = nombre de soumissions deja faites + 1
        List<SoumissionLivrable> existantes = soumissionRepository
                .findByLivrableAttenduIdAndEtudiantIdOrderByNumeroVersionAsc(livrableId, etu.getId());
        int version = existantes.size() + 1;

        String nomStocke = storageService.stocker(fichier);

        SoumissionLivrable s = new SoumissionLivrable();
        s.setLivrableAttendu(livrable);
        s.setEtudiant(etu);
        s.setStatut(StatutLivrable.SOUMIS);
        s.setNumeroVersion(version);
        s.setDateDepot(Instant.now());
        s.setCommentaireEtudiant(commentaireEtudiant);
        // URL de telechargement servie par le backend
        s.setFichierUrl("/api/etudiant/fichiers/" + nomStocke);
        SoumissionLivrable saved = soumissionRepository.save(s);

        // Notifier l'encadrant du projet
        Projet projet = livrable.getProjet();
        if (projet != null && projet.getEncadrant() != null) {
            notificationRepository.save(new Notification(
                    "Nouveau depot : " + livrable.getNom() + " (v" + version + ") par "
                            + etu.getPrenom() + " " + etu.getNom(),
                    "DEPOT_LIVRABLE", projet.getEncadrant()));
        }

        return SoumissionEtudiantDto.from(saved, List.of());
    }

    /** Notifications de l'etudiant connecte. */
    public List<NotificationDto> mesNotifications(String email) {
        Utilisateur etu = courant(email);
        return notificationRepository.findByDestinataireIdOrderByDateEnvoiDesc(etu.getId()).stream()
                .map(NotificationDto::from)
                .collect(Collectors.toList());
    }

    /** Echeances des livrables du projet de l'etudiant (calendrier). */
    public List<ma.ensias.livrables.dto.EcheanceDto> echeances(String email) {
        Utilisateur etu = courant(email);
        Projet projet = projetDeLEtudiant(etu);
        return livrableRepository.findByProjetId(projet.getId()).stream()
                .filter(l -> l.getDateLimite() != null)
                .map(ma.ensias.livrables.dto.EcheanceDto::from)
                .collect(Collectors.toList());
    }

    // ===================== ISSUES =====================

    /** Issues ouvertes par l'etudiant sur son projet. */
    public List<IssueDto> mesIssues(String email) {
        Utilisateur etu = courant(email);
        return issueRepository.findByDeclarantId(etu.getId()).stream()
                .map(IssueDto::from)
                .collect(Collectors.toList());
    }

    /** Ouvre une issue sur le projet de l'etudiant. */
    @Transactional
    public IssueDto ouvrirIssue(String email, String titre, String description,
                                String type, String prioriteStr) {
        Utilisateur etu = courant(email);
        Projet projet = projetDeLEtudiant(etu);

        Issue issue = new Issue();
        issue.setTitre(titre);
        issue.setDescription(description);
        issue.setType(type);
        issue.setStatut(StatutIssue.OPEN);
        if (prioriteStr != null && !prioriteStr.isBlank()) {
            try {
                issue.setPriorite(PrioriteIssue.valueOf(prioriteStr));
            } catch (IllegalArgumentException e) {
                throw new ResponseStatusException(BAD_REQUEST, "Priorite invalide : " + prioriteStr);
            }
        }
        issue.setProjet(projet);
        issue.setDeclarant(etu);
        Issue saved = issueRepository.save(issue);

        // Notifier l'encadrant
        if (projet.getEncadrant() != null) {
            notificationRepository.save(new Notification(
                    "Nouvelle issue \"" + titre + "\" sur le groupe " + projet.getNom(),
                    "ISSUE_OUVERTE", projet.getEncadrant()));
        }
        return IssueDto.from(saved);
    }
}
