package ma.ensias.livrables;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;

/**
 * Test de fumee : verifie que le contexte Spring se charge correctement
 * (toutes les beans, la securite et la base sont configurees sans erreur).
 */
@SpringBootTest
class LivrablesApplicationTests {

    static {
        // SQLite ne cree pas le dossier parent : on le garantit avant le contexte.
        new File("./data/test-uploads").mkdirs();
    }

    @Test
    void contextLoads() {
        // Si le contexte ne se charge pas, ce test echoue automatiquement.
    }
}
