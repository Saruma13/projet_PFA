package ma.ensias.livrables.config;

import ma.ensias.livrables.domain.*;
import ma.ensias.livrables.domain.enums.Role;
import ma.ensias.livrables.domain.enums.StatutLivrable;
import ma.ensias.livrables.domain.enums.StatutProjet;
import ma.ensias.livrables.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Cree des donnees de demonstration au premier demarrage : comptes (un par
 * role) et un scenario complet (promotion -> groupe -> etudiant -> livrables
 * -> soumissions) pour pouvoir tester les espaces admin et encadrant.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UtilisateurRepository utilisateurRepository;
    private final PromotionRepository promotionRepository;
    private final ProjetRepository projetRepository;
    private final LivrableAttenduRepository livrableRepository;
    private final SoumissionLivrableRepository soumissionRepository;
    private final IssueRepository issueRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataInitializer(UtilisateurRepository utilisateurRepository,
                           PromotionRepository promotionRepository,
                           ProjetRepository projetRepository,
                           LivrableAttenduRepository livrableRepository,
                           SoumissionLivrableRepository soumissionRepository,
                           IssueRepository issueRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.seed.admin-email}") String adminEmail,
                           @Value("${app.seed.admin-password}") String adminPassword) {
        this.utilisateurRepository = utilisateurRepository;
        this.promotionRepository = promotionRepository;
        this.projetRepository = projetRepository;
        this.livrableRepository = livrableRepository;
        this.soumissionRepository = soumissionRepository;
        this.issueRepository = issueRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (utilisateurRepository.count() > 0) {
            log.info("Des utilisateurs existent deja, initialisation ignoree.");
            return;
        }

        Promotion promo = promotionRepository.save(new Promotion("2GINF - 2024/2025", 2025));

        creer(adminEmail, adminPassword, "Admin", "ENSIAS", Role.ADMIN, null);
        Utilisateur encadrant = creer("encadrant@ensias.ma", "Encadrant@123", "Bennani", "Karim", Role.ENCADRANT, null);
        Utilisateur etudiant = creer("etudiant@ensias.ma", "Etudiant@123", "Alaoui", "Sara", Role.ETUDIANT, promo);

        // --- Scenario de demonstration pour l'espace encadrant ---
        // Un groupe (projet) supervise par l'encadrant de demo
        Projet groupe = new Projet("G1 - Plateforme de livrables", "Projet de demonstration", StatutProjet.EN_COURS);
        groupe.setPromotion(promo);
        groupe.setEncadrant(encadrant);
        groupe = projetRepository.save(groupe);

        // L'etudiant de demo est membre de ce groupe
        etudiant.setProjet(groupe);
        utilisateurRepository.save(etudiant);

        // Un second etudiant membre
        Utilisateur etudiant2 = creer("etudiant2@ensias.ma", "Etudiant@123", "Idrissi", "Yassine", Role.ETUDIANT, promo);
        etudiant2.setProjet(groupe);
        utilisateurRepository.save(etudiant2);

        // Trois livrables attendus
        LivrableAttendu l1 = livrable("Cahier des charges", LocalDate.now().minusDays(20), LocalDate.now().minusDays(5), groupe);
        LivrableAttendu l2 = livrable("Rapport intermediaire", LocalDate.now().minusDays(10), LocalDate.now().plusDays(10), groupe);
        LivrableAttendu l3 = livrable("Code source", LocalDate.now(), LocalDate.now().plusDays(30), groupe);

        // Soumissions de differents statuts pour illustrer le tableau de bord
        soumission(l1, etudiant, StatutLivrable.VALIDE, "uploads/cahier_charges_v1.pdf", null);
        soumission(l2, etudiant, StatutLivrable.SOUMIS, "uploads/rapport_inter_v1.pdf", null);
        // l3 : pas encore soumis

        // Une issue signalee par l'etudiant sur le groupe
        Issue issue = new Issue();
        issue.setTitre("Probleme d'acces au depot Git");
        issue.setDescription("Le groupe n'arrive pas a pousser sur le depot");
        issue.setType("technique");
        issue.setProjet(groupe);
        issue.setDeclarant(etudiant);
        issueRepository.save(issue);

        log.info("=================================================================");
        log.info(" Comptes de demonstration crees :");
        log.info("   ADMIN     -> {} / {}", adminEmail, adminPassword);
        log.info("   ENCADRANT -> encadrant@ensias.ma / Encadrant@123");
        log.info("   ETUDIANT  -> etudiant@ensias.ma / Etudiant@123");
        log.info(" Scenario : groupe '{}' supervise par l'encadrant de demo.", groupe.getNom());
        log.info("=================================================================");
    }

    private Utilisateur creer(String email, String motDePasse, String nom, String prenom,
                              Role role, Promotion promotion) {
        Utilisateur u = new Utilisateur(email, passwordEncoder.encode(motDePasse), nom, prenom, role);
        u.setPromotion(promotion);
        return utilisateurRepository.save(u);
    }

    private LivrableAttendu livrable(String nom, LocalDate lancement, LocalDate limite, Projet projet) {
        LivrableAttendu l = new LivrableAttendu(nom, limite, "pdf,docx,zip");
        l.setDateLancement(lancement);
        l.setProjet(projet);
        return livrableRepository.save(l);
    }

    private void soumission(LivrableAttendu livrable, Utilisateur etudiant,
                            StatutLivrable statut, String url, String motifRejet) {
        SoumissionLivrable s = new SoumissionLivrable();
        s.setLivrableAttendu(livrable);
        s.setEtudiant(etudiant);
        s.setStatut(statut);
        s.setFichierUrl(url);
        s.setMotifRejet(motifRejet);
        s.setDateDepot(Instant.now());
        s.setNumeroVersion(1);
        soumissionRepository.save(s);
    }
}
