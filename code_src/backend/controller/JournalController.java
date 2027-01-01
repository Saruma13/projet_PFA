package ma.ensias.livrables.controller;

import ma.ensias.livrables.dto.JournalActiviteDto;
import ma.ensias.livrables.service.JournalService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Consultation du journal d'activite (tracabilite). Reserve a l'administrateur.
 */
@RestController
@RequestMapping("/api/admin/journal")
@PreAuthorize("hasRole('ADMIN')")
public class JournalController {

    private final JournalService journalService;

    public JournalController(JournalService journalService) {
        this.journalService = journalService;
    }

    /** Les dernieres actions enregistrees (qui a fait quoi et quand). */
    @GetMapping
    public List<JournalActiviteDto> historique() {
        return journalService.historique();
    }
}
