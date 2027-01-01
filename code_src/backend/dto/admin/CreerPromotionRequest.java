package ma.ensias.livrables.dto.admin;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Creation d'une promotion (annee scolaire). */
public record CreerPromotionRequest(
        @NotBlank(message = "Le libelle est obligatoire.")
        String libelle,

        @NotNull(message = "L'annee academique est obligatoire.")
        @Min(value = 2000, message = "Annee invalide.")
        @Max(value = 2100, message = "Annee invalide.")
        Integer anneeAcademique
) {
}
