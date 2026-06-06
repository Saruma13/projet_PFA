package ma.ensias.livrables.dto.etudiant;

import jakarta.validation.constraints.NotBlank;

/** Ouverture d'une issue par l'etudiant. */
public record OuvrirIssueRequest(
        @NotBlank(message = "Le titre est obligatoire.")
        String titre,

        String description,
        String type,
        String priorite
) {
}
