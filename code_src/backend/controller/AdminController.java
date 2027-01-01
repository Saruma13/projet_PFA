package ma.ensias.livrables.controller;

import jakarta.validation.Valid;
import ma.ensias.livrables.dto.UtilisateurDto;
import ma.ensias.livrables.dto.admin.*;
import ma.ensias.livrables.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Endpoints de l'espace administrateur.
 * Toutes les routes necessitent le role ADMIN (RBAC via @PreAuthorize).
 *
 * Cas d'usage UML couverts :
 *  - Creer promotion et inscrire groupes
 *  - Creer comptes encadrants / etudiants
 *  - Assigner encadrants aux projets
 *  - Definir livrables attendus + deadlines
 *  - Consulter tableau de bord
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // ---------- Promotions ----------
    @PostMapping("/promotions")
    public ResponseEntity<PromotionDto> creerPromotion(@Valid @RequestBody CreerPromotionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.creerPromotion(req));
    }

    @GetMapping("/promotions")
    public List<PromotionDto> listerPromotions() {
        return adminService.listerPromotions();
    }

    /** Statistiques d'une promotion donnee (archive). */
    @GetMapping("/promotions/{id}/stats")
    public DashboardStatsDto statsPromotion(@PathVariable String id) {
        return adminService.statsPourPromotion(id);
    }

    /** Avancement par groupe d'une promotion donnee (archive). */
    @GetMapping("/promotions/{id}/avancement")
    public List<AvancementGroupeDto> avancementPromotion(@PathVariable String id) {
        return adminService.avancementPourPromotion(id);
    }

    /** Export CSV de l'archive d'avancement d'une promotion donnee. */
    @GetMapping("/promotions/{id}/export")
    public ResponseEntity<byte[]> exporterPromotion(@PathVariable String id) {
        String csv = adminService.exporterAvancementCsvPourPromotion(id);
        byte[] contenu = csv.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String nomFichier = "archive-promotion-" + id + "-" + java.time.LocalDate.now() + ".csv";
        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + nomFichier + "\"")
                .contentType(new org.springframework.http.MediaType("text", "csv",
                        java.nio.charset.StandardCharsets.UTF_8))
                .body(contenu);
    }

    // ---------- Encadrants ----------
    @PostMapping("/encadrants")
    public ResponseEntity<UtilisateurDto> creerEncadrant(@Valid @RequestBody CreerUtilisateurRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.creerEncadrant(req));
    }

    @GetMapping("/encadrants")
    public List<UtilisateurDto> listerEncadrants() {
        return adminService.listerEncadrants();
    }

    // ---------- Etudiants ----------
    @PostMapping("/etudiants")
    public ResponseEntity<UtilisateurDto> creerEtudiant(@Valid @RequestBody CreerUtilisateurRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.creerEtudiant(req));
    }

    @GetMapping("/etudiants")
    public List<UtilisateurDto> listerEtudiants() {
        return adminService.listerEtudiants();
    }

    /**
     * Reinitialise le mot de passe d'un utilisateur (encadrant ou etudiant).
     * Renvoie un mot de passe temporaire a communiquer a l'utilisateur ;
     * celui-ci devra le changer a sa prochaine connexion.
     */
    @PostMapping("/utilisateurs/{id}/reinitialiser-mot-de-passe")
    public ResponseEntity<Map<String, String>> reinitialiserMotDePasse(@PathVariable String id) {
        String motDePasseTemporaire = adminService.reinitialiserMotDePasse(id);
        return ResponseEntity.ok(Map.of(
                "motDePasseTemporaire", motDePasseTemporaire,
                "message", "Mot de passe réinitialisé. Communiquez ce mot de passe temporaire à "
                        + "l'utilisateur : il devra le changer à sa prochaine connexion."));
    }

    // ---------- Groupes (projets) ----------
    @PostMapping("/groupes")
    public ResponseEntity<GroupeDto> creerGroupe(@Valid @RequestBody CreerGroupeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.creerGroupe(req));
    }

    @GetMapping("/groupes")
    public List<GroupeDto> listerGroupes() {
        return adminService.listerGroupes();
    }

    // ---------- Livrables attendus ----------
    @PostMapping("/livrables")
    public ResponseEntity<LivrableDto> creerLivrable(@Valid @RequestBody CreerLivrableRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.creerLivrable(req));
    }

    @GetMapping("/livrables")
    public List<LivrableDto> listerLivrables() {
        return adminService.listerLivrables();
    }

    // ---------- Tableau de bord ----------
    @GetMapping("/dashboard/stats")
    public DashboardStatsDto stats() {
        return adminService.stats();
    }

    @GetMapping("/dashboard/avancement")
    public List<AvancementGroupeDto> avancement() {
        return adminService.avancementParGroupe();
    }

    /** Echeances de tous les livrables (calendrier admin). */
    @GetMapping("/echeances")
    public List<ma.ensias.livrables.dto.EcheanceDto> echeances() {
        return adminService.echeances();
    }

    /** Toutes les issues de la plateforme (avec leur statut). */
    @GetMapping("/issues")
    public List<ma.ensias.livrables.dto.encadrant.IssueDto> issues() {
        return adminService.listerIssues();
    }

    /**
     * Export CSV du rapport d'avancement (stats globales + detail par groupe).
     * Renvoie un fichier telechargeable, pour produire des rapports direction.
     */
    @GetMapping("/dashboard/export")
    public ResponseEntity<byte[]> exporterAvancement() {
        String csv = adminService.exporterAvancementCsv();
        byte[] contenu = csv.getBytes(java.nio.charset.StandardCharsets.UTF_8);

        String nomFichier = "rapport-avancement-"
                + java.time.LocalDate.now() + ".csv";

        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + nomFichier + "\"")
                .contentType(new org.springframework.http.MediaType("text", "csv",
                        java.nio.charset.StandardCharsets.UTF_8))
                .body(contenu);
    }
}
