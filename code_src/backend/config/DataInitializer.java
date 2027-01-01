package ma.ensias.livrables.config;

import ma.ensias.livrables.domain.Utilisateur;
import ma.ensias.livrables.domain.enums.Role;
import ma.ensias.livrables.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Initialise la base au premier demarrage : cree uniquement le compte
 * administrateur. L'administrateur cree ensuite lui-meme les promotions,
 * comptes, groupes et livrables via l'interface.
 *
 * Ne s'execute que si la base est vide (aucun utilisateur).
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataInitializer(UtilisateurRepository utilisateurRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.seed.admin-email}") String adminEmail,
                           @Value("${app.seed.admin-password}") String adminPassword) {
        this.utilisateurRepository = utilisateurRepository;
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

        Utilisateur admin = new Utilisateur(
                adminEmail, passwordEncoder.encode(adminPassword), "Admin", "ENSIAS", Role.ADMIN);
        utilisateurRepository.save(admin);

        log.info("=================================================================");
        log.info(" Base initialisee avec le seul compte administrateur :");
        log.info("   ADMIN -> {} / {}", adminEmail, adminPassword);
        log.info(" Creez vos donnees (promotions, comptes, groupes...) via l'app.");
        log.info("=================================================================");
    }
}
