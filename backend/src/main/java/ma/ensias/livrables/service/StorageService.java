package ma.ensias.livrables.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

/**
 * Stockage des fichiers de livrables dans un repertoire serveur local
 * (conforme au choix d'architecture : "Repertoire serveur local").
 */
@Service
public class StorageService {

    private final Path racine;

    public StorageService(@Value("${app.storage.location}") String location) {
        this.racine = Paths.get(location).toAbsolutePath().normalize();
        try {
            Files.createDirectories(racine);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de creer le repertoire de stockage : " + racine, e);
        }
    }

    /**
     * Enregistre un fichier televerse et renvoie le nom de fichier stocke
     * (unique). Le nom d'origine est conserve en suffixe pour lisibilite.
     */
    public String stocker(MultipartFile fichier) {
        if (fichier == null || fichier.isEmpty()) {
            throw new ResponseStatusException(BAD_REQUEST, "Le fichier est vide.");
        }
        String nomOriginal = fichier.getOriginalFilename() != null
                ? Paths.get(fichier.getOriginalFilename()).getFileName().toString()
                : "fichier";
        // Nettoie le nom et prefixe par un identifiant unique pour eviter les collisions
        String nomSafe = nomOriginal.replaceAll("[^a-zA-Z0-9._-]", "_");
        String nomStocke = UUID.randomUUID() + "__" + nomSafe;

        try {
            Path cible = racine.resolve(nomStocke).normalize();
            // Securite : empeche l'ecriture hors du repertoire racine
            if (!cible.getParent().equals(racine)) {
                throw new ResponseStatusException(BAD_REQUEST, "Nom de fichier invalide.");
            }
            Files.copy(fichier.getInputStream(), cible, StandardCopyOption.REPLACE_EXISTING);
            return nomStocke;
        } catch (IOException e) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "Echec de l'enregistrement du fichier.");
        }
    }

    /** Resout un nom de fichier stocke en chemin absolu, en empechant le path traversal. */
    public Path chemin(String nomStocke) {
        Path cible = racine.resolve(nomStocke).normalize();
        if (!cible.startsWith(racine)) {
            throw new ResponseStatusException(BAD_REQUEST, "Chemin de fichier invalide.");
        }
        return cible;
    }

    /** Nom d'origine lisible (sans le prefixe UUID) pour le telechargement. */
    public String nomOriginal(String nomStocke) {
        int sep = nomStocke.indexOf("__");
        return (sep >= 0 && sep + 2 < nomStocke.length())
                ? nomStocke.substring(sep + 2)
                : nomStocke;
    }
}
