package ma.ensias.livrables.service;

import ma.ensias.livrables.domain.*;
import ma.ensias.livrables.domain.enums.StatutIssue;
import ma.ensias.livrables.domain.enums.StatutLivrable;
import ma.ensias.livrables.dto.admin.GroupeDto;
import ma.ensias.livrables.dto.encadrant.*;
import ma.ensias.livrables.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

/**
 * Logique metier de l'espace encadrant : groupes supervises, indicateurs du
 * tableau de bord (progression par groupe, statut general) et notifications.
 */
@Service
public class EncadrantService {

    private final UtilisateurRepository utilisateurRepository;
    private final ProjetRepository projetRepository;
    private final LivrableAttenduRepository livrableRepository;
    private final SoumissionLivrableRepository soumissionRepository;
    private final IssueRepository issueRepository;
    private final NotificationRepository notificationRepository;
    private final CommentaireRepository commentaireRepository;

    public EncadrantService(UtilisateurRepository utilisateurRepository,
                            ProjetRepository projetRepository,
                            LivrableAttenduRepository livrableRepository,
                            SoumissionLivrableRepository soumissionRepository,
                            IssueRepository issueRepository,
                            NotificationRepository notificationRepository,
                            CommentaireRepository commentaireRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.projetRepository = projetRepository;
        this.livrableRepository = livrableRepository;
        this.soumissionRepository = soumissionRepository;
        this.issueRepository = issueRepository;
        this.notificationRepository = notificationRepository;
        this.commentaireRepository = commentaireRepository;
    }

    private Utilisateur courant(String email) {
        return utilisateurRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Utilisateur introuvable."));
    }

    /** Groupes (projets) supervises par l'encadrant connecte. */
    public List<GroupeDto> mesGroupes(String email) {
        Utilisateur enc = courant(email);
        return projetRepository.findByEncadrantId(enc.getId()).stream()
                .map(GroupeDto::from)
                .collect(Collectors.toList());
    }

    /** Verifie que le projet est bien supervise par l'encadrant connecte. */
    private Projet projetSupervise(String email, String projetId) {
        Utilisateur enc = courant(email);
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Groupe introuvable."));
        if (projet.getEncadrant() == null || !projet.getEncadrant().getId().equals(enc.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "Ce groupe n'est pas supervise par vous.");
        }
        return projet;
    }

    /** Detail d'un groupe : membres + projet + soumissions de livrables. */
    public GroupeDetailDto detailGroupe(String email, String projetId) {
        Projet projet = projetSupervise(email, projetId);

        List<MembreDto> membres = utilisateurRepository.findByProjetId(projetId).stream()
                .map(MembreDto::from)
                .collect(Collectors.toList());

        // Toutes les soumissions des livrables attendus de ce projet
        List<SoumissionDto> soumissions = new ArrayList<>();
        for (LivrableAttendu l : livrableRepository.findByProjetId(projetId)) {
            for (SoumissionLivrable s : soumissionRepository.findByLivrableAttenduId(l.getId())) {
                List<CommentaireDto> commentaires = commentaireRepository.findBySoumissionId(s.getId())
                        .stream().map(CommentaireDto::from).collect(Collectors.toList());
                soumissions.add(SoumissionDto.from(s, commentaires));
            }
        }

        return new GroupeDetailDto(
                projet.getId(),
                projet.getNom(),
                projet.getDescription(),
                projet.getStatut() != null ? projet.getStatut().name() : null,
                membres,
                soumissions);
    }

    /** Valide une soumission (livrable accepte). */
    @Transactional
    public SoumissionDto validerSoumission(String email, String soumissionId) {
        SoumissionLivrable s = chargerSoumissionSupervisee(email, soumissionId);
        s.setStatut(StatutLivrable.VALIDE);
        s.setMotifRejet(null);
        notifierEtudiant(s, "Votre livrable \"" + nomLivrable(s) + "\" a été validé.");
        return SoumissionDto.from(soumissionRepository.save(s));
    }

    /**
     * Rejette une soumission : passe en statut REJETE ("A corriger").
     * Le motif est facultatif ici (l'encadrant peut detailler via un commentaire).
     */
    @Transactional
    public SoumissionDto rejeterSoumission(String email, String soumissionId, String motif) {
        SoumissionLivrable s = chargerSoumissionSupervisee(email, soumissionId);
        s.setStatut(StatutLivrable.REJETE);
        s.setMotifRejet(motif);
        String suffixe = (motif != null && !motif.isBlank()) ? " : " + motif : ".";
        notifierEtudiant(s, "Votre livrable \"" + nomLivrable(s) + "\" est à corriger" + suffixe);
        return SoumissionDto.from(soumissionRepository.save(s));
    }

    /** Reinitialise le statut d'une soumission (fleche "annuler" de la maquette). */
    @Transactional
    public SoumissionDto reinitialiserSoumission(String email, String soumissionId) {
        SoumissionLivrable s = chargerSoumissionSupervisee(email, soumissionId);
        s.setStatut(StatutLivrable.SOUMIS);
        s.setMotifRejet(null);
        return SoumissionDto.from(soumissionRepository.save(s));
    }

    /** Ajoute un commentaire de l'encadrant sur une soumission. */
    @Transactional
    public CommentaireDto ajouterCommentaire(String email, String soumissionId, String contenu) {
        Utilisateur enc = courant(email);
        SoumissionLivrable s = chargerSoumissionSupervisee(email, soumissionId);
        Commentaire c = new Commentaire(contenu);
        c.setEncadrant(enc);
        c.setSoumission(s);
        Commentaire saved = commentaireRepository.save(c);
        notifierEtudiant(s, "Nouveau commentaire sur \"" + nomLivrable(s) + "\" : " + contenu);
        return CommentaireDto.from(saved);
    }

    /** Charge une soumission en verifiant qu'elle releve d'un groupe supervise. */
    private SoumissionLivrable chargerSoumissionSupervisee(String email, String soumissionId) {
        Utilisateur enc = courant(email);
        SoumissionLivrable s = soumissionRepository.findById(soumissionId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Soumission introuvable."));
        LivrableAttendu l = s.getLivrableAttendu();
        Projet projet = (l != null) ? l.getProjet() : null;
        if (projet == null || projet.getEncadrant() == null
                || !projet.getEncadrant().getId().equals(enc.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "Cette soumission ne releve pas de vos groupes.");
        }
        return s;
    }

    private String nomLivrable(SoumissionLivrable s) {
        return s.getLivrableAttendu() != null ? s.getLivrableAttendu().getNom() : "livrable";
    }

    /** Cree une notification destinee a l'etudiant ayant soumis. */
    private void notifierEtudiant(SoumissionLivrable s, String message) {
        if (s.getEtudiant() != null) {
            Notification n = new Notification(message, "EVALUATION_LIVRABLE", s.getEtudiant());
            notificationRepository.save(n);
        }
    }

    /** Progression par groupe : livrables valides / corriges / non soumis. */
    public ProgressionDto progression(String email) {
        Utilisateur enc = courant(email);
        List<Projet> projets = projetRepository.findByEncadrantId(enc.getId());

        List<String> groupes = new ArrayList<>();
        List<Integer> valide = new ArrayList<>();
        List<Integer> corrige = new ArrayList<>();
        List<Integer> pasSoumis = new ArrayList<>();

        for (Projet p : projets) {
            groupes.add(p.getNom());
            int nbValide = 0, nbCorrige = 0, nbPasSoumis = 0;

            List<LivrableAttendu> livrables = livrableRepository.findByProjetId(p.getId());
            for (LivrableAttendu l : livrables) {
                List<SoumissionLivrable> soumissions = soumissionRepository.findByLivrableAttenduId(l.getId());
                if (soumissions.isEmpty()) {
                    nbPasSoumis++;
                    continue;
                }
                boolean estValide = soumissions.stream().anyMatch(s -> s.getStatut() == StatutLivrable.VALIDE);
                boolean estCorrige = soumissions.stream().anyMatch(s ->
                        s.getStatut() == StatutLivrable.EN_REVISION || s.getStatut() == StatutLivrable.REJETE);
                if (estValide) {
                    nbValide++;
                } else if (estCorrige) {
                    nbCorrige++;
                } else {
                    // soumis mais pas encore traite : compte comme corrige en cours
                    nbCorrige++;
                }
            }
            valide.add(nbValide);
            corrige.add(nbCorrige);
            pasSoumis.add(nbPasSoumis);
        }
        return new ProgressionDto(groupes, valide, corrige, pasSoumis);
    }

    /**
     * Statut general (camembert) : repartition en pourcentages entre
     * livrables corriges/valides, livrables a reviser, et issues ouvertes.
     */
    public StatutGeneralDto statutGeneral(String email) {
        Utilisateur enc = courant(email);
        List<Projet> projets = projetRepository.findByEncadrantId(enc.getId());

        long corrige = 0;
        long aReviser = 0;
        long issuesOuvertes = 0;

        for (Projet p : projets) {
            for (LivrableAttendu l : livrableRepository.findByProjetId(p.getId())) {
                for (SoumissionLivrable s : soumissionRepository.findByLivrableAttenduId(l.getId())) {
                    if (s.getStatut() == StatutLivrable.VALIDE) {
                        corrige++;
                    } else if (s.getStatut() == StatutLivrable.EN_REVISION
                            || s.getStatut() == StatutLivrable.REJETE
                            || s.getStatut() == StatutLivrable.SOUMIS) {
                        aReviser++;
                    }
                }
            }
            issuesOuvertes += issueRepository.findByProjetId(p.getId()).stream()
                    .filter(i -> i.getStatut() != StatutIssue.DONE)
                    .count();
        }

        long total = corrige + aReviser + issuesOuvertes;
        if (total == 0) {
            return new StatutGeneralDto(0, 0, 0);
        }
        double pCorrige = arrondi(corrige * 100.0 / total);
        double pReviser = arrondi(aReviser * 100.0 / total);
        double pIssues = arrondi(issuesOuvertes * 100.0 / total);
        return new StatutGeneralDto(pCorrige, pReviser, pIssues);
    }

    private double arrondi(double v) {
        return Math.round(v * 10.0) / 10.0;
    }

    /** Notifications de l'encadrant connecte (les plus recentes d'abord). */
    public List<NotificationDto> mesNotifications(String email) {
        Utilisateur enc = courant(email);
        return notificationRepository.findByDestinataireIdOrderByDateEnvoiDesc(enc.getId()).stream()
                .map(NotificationDto::from)
                .collect(Collectors.toList());
    }

    /** Echeances des livrables des groupes supervises (calendrier encadrant). */
    public List<ma.ensias.livrables.dto.EcheanceDto> echeances(String email) {
        Utilisateur enc = courant(email);
        List<ma.ensias.livrables.dto.EcheanceDto> resultat = new ArrayList<>();
        for (Projet p : projetRepository.findByEncadrantId(enc.getId())) {
            for (LivrableAttendu l : livrableRepository.findByProjetId(p.getId())) {
                if (l.getDateLimite() != null) {
                    resultat.add(ma.ensias.livrables.dto.EcheanceDto.from(l));
                }
            }
        }
        return resultat;
    }

    // ===================== ISSUES =====================

    /** Liste des issues signalees sur les groupes supervises par l'encadrant. */
    public List<IssueDto> mesIssues(String email) {
        Utilisateur enc = courant(email);
        List<IssueDto> resultat = new ArrayList<>();
        for (Projet p : projetRepository.findByEncadrantId(enc.getId())) {
            for (Issue i : issueRepository.findByProjetId(p.getId())) {
                resultat.add(IssueDto.from(i));
            }
        }
        return resultat;
    }

    /** Change le statut d'une issue (In progress / Done...). */
    @Transactional
    public IssueDto changerStatutIssue(String email, String issueId, String statutStr) {
        Utilisateur enc = courant(email);
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Issue introuvable."));

        Projet projet = issue.getProjet();
        if (projet == null || projet.getEncadrant() == null
                || !projet.getEncadrant().getId().equals(enc.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "Cette issue ne releve pas de vos groupes.");
        }

        StatutIssue statut;
        try {
            statut = StatutIssue.valueOf(statutStr);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Statut d'issue invalide : " + statutStr);
        }

        issue.setStatut(statut);
        if (statut == StatutIssue.DONE) {
            issue.setDateResolution(java.time.Instant.now());
        } else {
            issue.setDateResolution(null);
        }

        // Notifier le declarant du changement d'etat
        if (issue.getDeclarant() != null) {
            notificationRepository.save(new Notification(
                    "L'issue \"" + issue.getTitre() + "\" est maintenant : " + statut.name(),
                    "ISSUE_STATUT", issue.getDeclarant()));
        }

        return IssueDto.from(issueRepository.save(issue));
    }
}
