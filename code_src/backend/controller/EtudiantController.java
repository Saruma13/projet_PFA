package ma.ensias.livrables.controller;

import jakarta.validation.Valid;
import ma.ensias.livrables.dto.encadrant.IssueDto;
import ma.ensias.livrables.dto.encadrant.NotificationDto;
import ma.ensias.livrables.dto.etudiant.LivrableEtudiantDto;
import ma.ensias.livrables.dto.etudiant.OuvrirIssueRequest;
import ma.ensias.livrables.dto.etudiant.ProjetEtudiantDto;
import ma.ensias.livrables.dto.etudiant.SoumissionEtudiantDto;
import ma.ensias.livrables.service.EtudiantService;
import ma.ensias.livrables.service.StorageService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

/**
 * Endpoints de l'espace etudiant (role ETUDIANT requis).
 * Cas d'usage UML : consulter livrables attendus, deposer un livrable,
 * consulter le statut, lire les commentaires, recevoir notifications,
 * ouvrir une issue.
 */
@RestController
@RequestMapping("/api/etudiant")
@PreAuthorize("hasRole('ETUDIANT')")
public class EtudiantController {

    private final EtudiantService etudiantService;
    private final StorageService storageService;

    public EtudiantController(EtudiantService etudiantService, StorageService storageService) {
        this.etudiantService = etudiantService;
        this.storageService = storageService;
    }

    @GetMapping("/projet")
    public ProjetEtudiantDto monProjet(Authentication auth) {
        return etudiantService.monProjet(auth.getName());
    }

    @GetMapping("/groupe/membres")
    public List<String> membres(Authentication auth) {
        return etudiantService.membresDeMonGroupe(auth.getName());
    }

    @GetMapping("/livrables")
    public List<LivrableEtudiantDto> mesLivrables(Authentication auth) {
        return etudiantService.mesLivrables(auth.getName());
    }

    @GetMapping("/livrables/{id}")
    public LivrableEtudiantDto detailLivrable(Authentication auth, @PathVariable String id) {
        return etudiantService.detailLivrable(auth.getName(), id);
    }

    /** Depot d'un livrable (fichier multipart + commentaire optionnel). */
    @PostMapping(value = "/livrables/{id}/deposer", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SoumissionEtudiantDto deposer(Authentication auth,
                                         @PathVariable String id,
                                         @RequestParam("fichier") MultipartFile fichier,
                                         @RequestParam(value = "commentaire", required = false) String commentaire) {
        return etudiantService.deposer(auth.getName(), id, fichier, commentaire);
    }

    /** Telechargement d'un fichier de livrable stocke (etudiant ou encadrant). */
    @GetMapping("/fichiers/{nom}")
    @PreAuthorize("hasAnyRole('ETUDIANT','ENCADRANT','ADMIN')")
    public ResponseEntity<Resource> telecharger(@PathVariable String nom) {
        Path chemin = storageService.chemin(nom);
        if (!Files.exists(chemin)) {
            throw new ResponseStatusException(NOT_FOUND, "Fichier introuvable.");
        }
        try {
            Resource resource = new UrlResource(chemin.toUri());
            String nomOriginal = storageService.nomOriginal(nom);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + nomOriginal + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (IOException e) {
            throw new ResponseStatusException(NOT_FOUND, "Fichier illisible.");
        }
    }

    @GetMapping("/notifications")
    public List<NotificationDto> notifications(Authentication auth) {
        return etudiantService.mesNotifications(auth.getName());
    }

    /** Echeances des livrables du projet (calendrier). */
    @GetMapping("/echeances")
    public List<ma.ensias.livrables.dto.EcheanceDto> echeances(Authentication auth) {
        return etudiantService.echeances(auth.getName());
    }

    @GetMapping("/issues")
    public List<IssueDto> mesIssues(Authentication auth) {
        return etudiantService.mesIssues(auth.getName());
    }

    @PostMapping("/issues")
    public IssueDto ouvrirIssue(Authentication auth, @Valid @RequestBody OuvrirIssueRequest req) {
        return etudiantService.ouvrirIssue(auth.getName(), req.titre(), req.description(),
                req.type(), req.priorite());
    }
}
