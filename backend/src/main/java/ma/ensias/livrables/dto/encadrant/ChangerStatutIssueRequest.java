package ma.ensias.livrables.dto.encadrant;

import jakarta.validation.constraints.NotBlank;

/** Changement de statut d'une issue (OPEN, IN_PROGRESS, BLOCKED, DONE). */
public record ChangerStatutIssueRequest(
        @NotBlank(message = "Le statut est obligatoire.")
        String statut
) {
}
