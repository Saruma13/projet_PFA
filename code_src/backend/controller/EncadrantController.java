package ma.ensias.livrables.controller;

import ma.ensias.livrables.dto.admin.GroupeDto;
import ma.ensias.livrables.dto.encadrant.*;
import ma.ensias.livrables.service.EncadrantService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints de l'espace encadrant (role ENCADRANT requis).
 * Cas d'usage UML : consulter les groupes supervises, consulter le tableau
 * de bord, recevoir des notifications.
 */
@RestController
@RequestMapping("/api/encadrant")
@PreAuthorize("hasRole('ENCADRANT')")
public class EncadrantController {

    private final EncadrantService encadrantService;

    public EncadrantController(EncadrantService encadrantService) {
        this.encadrantService = encadrantService;
    }

    @GetMapping("/groupes")
    public List<GroupeDto> mesGroupes(Authentication auth) {
        return encadrantService.mesGroupes(auth.getName());
    }

    /** Detail d'un groupe : membres, projet et soumissions de livrables. */
    @GetMapping("/groupes/{id}")
    public GroupeDetailDto detailGroupe(Authentication auth, @PathVariable String id) {
        return encadrantService.detailGroupe(auth.getName(), id);
    }

    /** Valider une soumission de livrable. */
    @PostMapping("/soumissions/{id}/valider")
    public SoumissionDto valider(Authentication auth, @PathVariable String id) {
        return encadrantService.validerSoumission(auth.getName(), id);
    }

    /** Rejeter une soumission et demander une correction. Motif facultatif. */
    @PostMapping("/soumissions/{id}/rejeter")
    public SoumissionDto rejeter(Authentication auth, @PathVariable String id,
                                 @RequestParam(value = "motif", required = false) String motif) {
        return encadrantService.rejeterSoumission(auth.getName(), id, motif);
    }

    /** Reinitialiser le statut d'une soumission (fleche annuler). */
    @PostMapping("/soumissions/{id}/reinitialiser")
    public SoumissionDto reinitialiser(Authentication auth, @PathVariable String id) {
        return encadrantService.reinitialiserSoumission(auth.getName(), id);
    }

    /** Ajouter un commentaire sur une soumission. */
    @PostMapping("/soumissions/{id}/commentaires")
    public CommentaireDto commenter(Authentication auth, @PathVariable String id,
                                    @Valid @RequestBody CommentaireRequest req) {
        return encadrantService.ajouterCommentaire(auth.getName(), id, req.contenu());
    }

    // ---------- Issues ----------
    @GetMapping("/issues")
    public List<IssueDto> mesIssues(Authentication auth) {
        return encadrantService.mesIssues(auth.getName());
    }

    @PostMapping("/issues/{id}/statut")
    public IssueDto changerStatutIssue(Authentication auth, @PathVariable String id,
                                       @Valid @RequestBody ChangerStatutIssueRequest req) {
        return encadrantService.changerStatutIssue(auth.getName(), id, req.statut());
    }

    @GetMapping("/dashboard/progression")
    public ProgressionDto progression(Authentication auth) {
        return encadrantService.progression(auth.getName());
    }

    @GetMapping("/dashboard/statut")
    public StatutGeneralDto statut(Authentication auth) {
        return encadrantService.statutGeneral(auth.getName());
    }

    @GetMapping("/notifications")
    public List<NotificationDto> notifications(Authentication auth) {
        return encadrantService.mesNotifications(auth.getName());
    }

    /** Echeances des livrables des groupes supervises (calendrier). */
    @GetMapping("/echeances")
    public List<ma.ensias.livrables.dto.EcheanceDto> echeances(Authentication auth) {
        return encadrantService.echeances(auth.getName());
    }
}
