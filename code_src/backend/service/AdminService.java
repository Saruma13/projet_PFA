package ma.ensias.livrables.service;

import ma.ensias.livrables.domain.*;
import ma.ensias.livrables.domain.enums.Role;
import ma.ensias.livrables.domain.enums.StatutLivrable;
import ma.ensias.livrables.domain.enums.StatutProjet;
import ma.ensias.livrables.dto.UtilisateurDto;
import ma.ensias.livrables.dto.admin.*;
import ma.ensias.livrables.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.*;

/**
 * Logique metier de l'espace administrateur :
 * gestion des promotions, comptes (encadrants/etudiants), groupes (projets),
 * livrables attendus et calcul des indicateurs du tableau de bord.
 */
@Service
public class AdminService {

    /** Caracteres utilises pour generer un mot de passe temporaire lisible. */
    private static final String ALPHABET =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UtilisateurRepository utilisateurRepository;
    private final PromotionRepository promotionRepository;
    private final ProjetRepository projetRepository;
    private final LivrableAttenduRepository livrableRepository;
    private final SoumissionLivrableRepository soumissionRepository;
    private final IssueRepository issueRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UtilisateurRepository utilisateurRepository,
                        PromotionRepository promotionRepository,
                        ProjetRepository projetRepository,
                        LivrableAttenduRepository livrableRepository,
                        SoumissionLivrableRepository soumissionRepository,
                        IssueRepository issueRepository,
                        PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.promotionRepository = promotionRepository;
        this.projetRepository = projetRepository;
        this.livrableRepository = livrableRepository;
        this.soumissionRepository = soumissionRepository;
        this.issueRepository = issueRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ===================== COMPTES / MOT DE PASSE =====================

    /**
     * Reinitialise le mot de passe d'un utilisateur : genere un mot de passe
     * temporaire, l'enregistre (hache) et force le changement a la prochaine
     * connexion. Renvoie le mot de passe temporaire en clair UNE SEULE FOIS
     * pour que l'administrateur le communique a l'utilisateur (il n'est jamais
     * stocke en clair ni reaffichable ensuite).
     */
    @Transactional
    public String reinitialiserMotDePasse(String utilisateurId) {
        Utilisateur u = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Utilisateur introuvable."));

        String motDePasseTemporaire = genererMotDePasseTemporaire();
        u.setMotDePasseHash(passwordEncoder.encode(motDePasseTemporaire));
        u.setDoitChangerMotDePasse(true);
        utilisateurRepository.save(u);
        return motDePasseTemporaire;
    }

    /** Genere un mot de passe temporaire aleatoire de 10 caracteres. */
    private String genererMotDePasseTemporaire() {
        StringBuilder sb = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        // Garantit la presence d'un chiffre et d'un caractere special.
        sb.append(RANDOM.nextInt(10)).append('@');
        return sb.toString();
    }

    // ===================== PROMOTIONS =====================
    @Transactional
    public PromotionDto creerPromotion(CreerPromotionRequest req) {
        Promotion p = new Promotion(req.libelle(), req.anneeAcademique());
        return PromotionDto.from(promotionRepository.save(p));
    }

    public List<PromotionDto> listerPromotions() {
        return promotionRepository.findAll().stream()
                .map(PromotionDto::from)
                .collect(Collectors.toList());
    }

    // ===================== COMPTES (encadrants / etudiants) =====================

    @Transactional
    public UtilisateurDto creerEncadrant(CreerUtilisateurRequest req) {
        Utilisateur u = creerUtilisateur(req, Role.ENCADRANT);
        // Assignation des groupes (projets) encadres, si fournis
        if (req.groupesIds() != null) {
            for (String groupeId : req.groupesIds()) {
                projetRepository.findById(groupeId).ifPresent(projet -> {
                    projet.setEncadrant(u);
                    projetRepository.save(projet);
                });
            }
        }
        return UtilisateurDto.from(u);
    }

    @Transactional
    public UtilisateurDto creerEtudiant(CreerUtilisateurRequest req) {
        Utilisateur u = creerUtilisateur(req, Role.ETUDIANT);
        if (req.projetId() != null && !req.projetId().isBlank()) {
            Projet projet = projetRepository.findById(req.projetId())
                    .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Groupe (projet) introuvable."));
            u.setProjet(projet);
        }
        utilisateurRepository.save(u);
        return UtilisateurDto.from(u);
    }

    private Utilisateur creerUtilisateur(CreerUtilisateurRequest req, Role role) {
        if (utilisateurRepository.existsByEmailIgnoreCase(req.email())) {
            throw new ResponseStatusException(CONFLICT, "Un compte existe déjà avec cet email.");
        }
        Utilisateur u = new Utilisateur(
                req.email(),
                passwordEncoder.encode(req.motDePasse()),
                req.nom(),
                req.prenom(),
                role);
        // Compte cree par l'admin : l'utilisateur devra changer son mot de passe
        // lors de sa premiere connexion.
        u.setDoitChangerMotDePasse(true);

        if (req.promotionId() != null && !req.promotionId().isBlank()) {
            Promotion promo = promotionRepository.findById(req.promotionId())
                    .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Promotion introuvable."));
            u.setPromotion(promo);
        }
        return utilisateurRepository.save(u);
    }

    public List<UtilisateurDto> listerEncadrants() {
        return utilisateurRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ENCADRANT)
                .map(UtilisateurDto::from)
                .collect(Collectors.toList());
    }

    public List<UtilisateurDto> listerEtudiants() {
        return utilisateurRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ETUDIANT)
                .map(UtilisateurDto::from)
                .collect(Collectors.toList());
    }

    // ===================== GROUPES (projets) =====================

    @Transactional
    public GroupeDto creerGroupe(CreerGroupeRequest req) {
        Projet p = new Projet(req.nom(), req.description(), StatutProjet.EN_COURS);
        if (req.promotionId() != null && !req.promotionId().isBlank()) {
            Promotion promo = promotionRepository.findById(req.promotionId())
                    .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Promotion introuvable."));
            p.setPromotion(promo);
        }
        if (req.encadrantId() != null && !req.encadrantId().isBlank()) {
            Utilisateur encadrant = utilisateurRepository.findById(req.encadrantId())
                    .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Encadrant introuvable."));
            if (encadrant.getRole() != Role.ENCADRANT) {
                throw new ResponseStatusException(BAD_REQUEST, "L'utilisateur choisi n'est pas un encadrant.");
            }
            p.setEncadrant(encadrant);
        }
        return GroupeDto.from(projetRepository.save(p));
    }

    public List<GroupeDto> listerGroupes() {
        return projetRepository.findAll().stream()
                .map(GroupeDto::from)
                .collect(Collectors.toList());
    }

    // ===================== LIVRABLES ATTENDUS =====================

    @Transactional
    public LivrableDto creerLivrable(CreerLivrableRequest req) {
        Projet projet = projetRepository.findById(req.projetId())
                .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Groupe (projet) introuvable."));

        LivrableAttendu l = new LivrableAttendu(req.titre(), req.dateLimite(), req.typesFichierAcceptes());
        l.setDateLancement(req.dateLancement());
        l.setProjet(projet);
        return LivrableDto.from(livrableRepository.save(l));
    }

    public List<LivrableDto> listerLivrables() {
        return livrableRepository.findAll().stream()
                .map(LivrableDto::from)
                .collect(Collectors.toList());
    }

    /** Echeances de tous les livrables (pour le calendrier admin). */
    public List<ma.ensias.livrables.dto.EcheanceDto> echeances() {
        return livrableRepository.findAll().stream()
                .filter(l -> l.getDateLimite() != null)
                .map(ma.ensias.livrables.dto.EcheanceDto::from)
                .collect(Collectors.toList());
    }

    /** Toutes les issues de la plateforme (avec leur statut), pour l'admin. */
    public List<ma.ensias.livrables.dto.encadrant.IssueDto> listerIssues() {
        return issueRepository.findAll().stream()
                .sorted(java.util.Comparator.comparing(
                        Issue::getDateCreation,
                        java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())))
                .map(ma.ensias.livrables.dto.encadrant.IssueDto::from)
                .collect(Collectors.toList());
    }

    // ===================== TABLEAU DE BORD =====================

    public DashboardStatsDto stats() {
        long etudiants = utilisateurRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ETUDIANT).count();
        long encadrants = utilisateurRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ENCADRANT).count();

        List<Projet> projets = projetRepository.findAll();
        long actifs = projets.stream().filter(p -> p.getStatut() == StatutProjet.EN_COURS).count();
        long valides = projets.stream().filter(p -> p.getStatut() == StatutProjet.TERMINE).count();

        // En attente : projets ayant au moins un livrable sans soumission.
        // En retard  : projets ayant un livrable dont la date limite est depassee
        //              sans soumission validee.
        long enAttente = projets.stream().filter(this::aLivrableEnAttente).count();
        long enRetard = projets.stream().filter(this::aLivrableEnRetard).count();

        return new DashboardStatsDto(etudiants, encadrants, actifs, enAttente, enRetard, valides);
    }

    private boolean aLivrableEnAttente(Projet projet) {
        List<LivrableAttendu> livrables = livrableRepository.findByProjetId(projet.getId());
        for (LivrableAttendu l : livrables) {
            if (soumissionRepository.findByLivrableAttenduId(l.getId()).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private boolean aLivrableEnRetard(Projet projet) {
        LocalDate today = LocalDate.now();
        List<LivrableAttendu> livrables = livrableRepository.findByProjetId(projet.getId());
        for (LivrableAttendu l : livrables) {
            if (l.getDateLimite() != null && l.getDateLimite().isBefore(today)) {
                boolean valide = soumissionRepository.findByLivrableAttenduId(l.getId()).stream()
                        .anyMatch(s -> s.getStatut() == StatutLivrable.VALIDE);
                if (!valide) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Avancement par groupe : pourcentage de livrables attendus ayant une
     * soumission VALIDE par rapport au total des livrables du groupe.
     */
    public List<AvancementGroupeDto> avancementParGroupe() {
        return projetRepository.findAll().stream()
                .sorted(Comparator.comparing(Projet::getNom, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::avancement)
                .collect(Collectors.toList());
    }

    // ===================== ARCHIVE PAR PROMOTION =====================

    /** Statistiques restreintes a une promotion donnee. */
    public DashboardStatsDto statsPourPromotion(String promotionId) {
        Promotion promo = promotionRepository.findById(promotionId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Promotion introuvable."));

        long etudiants = utilisateurRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ETUDIANT)
                .filter(u -> u.getPromotion() != null && promo.getId().equals(u.getPromotion().getId()))
                .count();

        List<Projet> projets = projetRepository.findByPromotionId(promotionId);

        // Encadrants distincts intervenant sur les projets de cette promotion
        long encadrants = projets.stream()
                .map(Projet::getEncadrant)
                .filter(java.util.Objects::nonNull)
                .map(Utilisateur::getId)
                .distinct()
                .count();

        long actifs = projets.stream().filter(p -> p.getStatut() == StatutProjet.EN_COURS).count();
        long valides = projets.stream().filter(p -> p.getStatut() == StatutProjet.TERMINE).count();
        long enAttente = projets.stream().filter(this::aLivrableEnAttente).count();
        long enRetard = projets.stream().filter(this::aLivrableEnRetard).count();

        return new DashboardStatsDto(etudiants, encadrants, actifs, enAttente, enRetard, valides);
    }

    /** Avancement par groupe restreint a une promotion donnee. */
    public List<AvancementGroupeDto> avancementPourPromotion(String promotionId) {
        if (!promotionRepository.existsById(promotionId)) {
            throw new ResponseStatusException(NOT_FOUND, "Promotion introuvable.");
        }
        return projetRepository.findByPromotionId(promotionId).stream()
                .sorted(Comparator.comparing(Projet::getNom, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::avancement)
                .collect(Collectors.toList());
    }

    /**
     * Genere un rapport CSV (UTF-8 avec BOM pour Excel) contenant :
     *  - un en-tete avec la date de generation,
     *  - les statistiques globales,
     *  - le detail de l'avancement par groupe.
     * Destine a produire des rapports pour la direction.
     */
    public String exporterAvancementCsv() {
        return construireCsv("Rapport d'avancement - Plateforme de depot de livrables (ENSIAS)",
                stats(), avancementParGroupe());
    }

    /** Variante de l'export limitee a une promotion (archive). */
    public String exporterAvancementCsvPourPromotion(String promotionId) {
        Promotion promo = promotionRepository.findById(promotionId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Promotion introuvable."));
        String titre = "Rapport d'avancement - Promotion " + promo.getLibelle() + " (ENSIAS)";
        return construireCsv(titre, statsPourPromotion(promotionId), avancementPourPromotion(promotionId));
    }

    /** Construit le contenu CSV a partir d'un titre, de stats et de lignes d'avancement. */
    private String construireCsv(String titre, DashboardStatsDto s, List<AvancementGroupeDto> lignes) {
        String separateur = ";"; // ';' = compatible Excel en locale FR

        StringBuilder sb = new StringBuilder();
        // BOM UTF-8 pour qu'Excel affiche correctement les accents
        sb.append('\uFEFF');

        sb.append(titre).append("\n");
        sb.append("Date de generation").append(separateur)
          .append(java.time.LocalDateTime.now()
                  .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
          .append("\n\n");

        // --- Statistiques globales ---
        sb.append("Statistiques globales").append("\n");
        sb.append("Indicateur").append(separateur).append("Valeur").append("\n");
        sb.append("Etudiants").append(separateur).append(s.etudiants()).append("\n");
        sb.append("Encadrants").append(separateur).append(s.encadrants()).append("\n");
        sb.append("Projets actifs").append(separateur).append(s.projetsActifs()).append("\n");
        sb.append("Projets en attente").append(separateur).append(s.enAttente()).append("\n");
        sb.append("Projets en retard").append(separateur).append(s.enRetard()).append("\n");
        sb.append("Projets valides").append(separateur).append(s.valides()).append("\n\n");

        // --- Avancement par groupe ---
        sb.append("Avancement par groupe").append("\n");
        sb.append("Groupe").append(separateur)
          .append("Encadrant").append(separateur)
          .append("Avancement (%)").append("\n");
        for (AvancementGroupeDto l : lignes) {
            sb.append(echapper(l.groupe(), separateur)).append(separateur)
              .append(echapper(l.encadrant(), separateur)).append(separateur)
              .append(l.pourcentage()).append("\n");
        }

        return sb.toString();
    }

    /** Echappe une valeur CSV (guillemets si elle contient le separateur ou des guillemets). */
    private String echapper(String valeur, String separateur) {
        if (valeur == null) {
            return "";
        }
        if (valeur.contains(separateur) || valeur.contains("\"") || valeur.contains("\n")) {
            return "\"" + valeur.replace("\"", "\"\"") + "\"";
        }
        return valeur;
    }

    private AvancementGroupeDto avancement(Projet projet) {
        List<LivrableAttendu> livrables = livrableRepository.findByProjetId(projet.getId());
        int total = livrables.size();
        int valides = 0;
        for (LivrableAttendu l : livrables) {
            boolean estValide = soumissionRepository.findByLivrableAttenduId(l.getId()).stream()
                    .anyMatch(s -> s.getStatut() == StatutLivrable.VALIDE);
            if (estValide) {
                valides++;
            }
        }
        int pourcentage = (total == 0) ? 0 : Math.round((valides * 100f) / total);
        String encadrant = projet.getEncadrant() != null
                ? "Pr. " + projet.getEncadrant().getNom()
                : "-";
        return new AvancementGroupeDto(projet.getNom(), encadrant, pourcentage);
    }
}
