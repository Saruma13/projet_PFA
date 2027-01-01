package ma.ensias.livrables;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;

/**
 * Point d'entree de la plateforme collaborative de depot, revision
 * et suivi des livrables academiques (ENSIAS - PFA).
 */
@SpringBootApplication
public class LivrablesApplication {

    public static void main(String[] args) {
        // SQLite ne cree pas le dossier parent du fichier de base de donnees.
        // On s'assure que ./data et ./data/uploads existent avant le demarrage.
        new File("./data/uploads").mkdirs();

        SpringApplication.run(LivrablesApplication.class, args);
    }
}
