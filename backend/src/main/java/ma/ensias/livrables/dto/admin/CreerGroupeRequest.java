package ma.ensias.livrables.dto.admin;

import jakarta.validation.constraints.NotBlank;

/** Creation d'un groupe (= projet) par l'administrateur. */
public record CreerGroupeRequest(
        @NotBlank(message = "Le nom du groupe est obligatoire.")
        String nom,

        String description,
        String promotionId,
        String encadrantId
) {
}
