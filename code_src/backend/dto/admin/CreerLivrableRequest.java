package ma.ensias.livrables.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** Creation d'un livrable attendu pour un groupe (projet). */
public record CreerLivrableRequest(
        @NotBlank(message = "Le titre est obligatoire.")
        String titre,

        @NotBlank(message = "Le groupe concerne est obligatoire.")
        String projetId,

        LocalDate dateLancement,

        @NotNull(message = "La date limite de depot est obligatoire.")
        LocalDate dateLimite,

        String typesFichierAcceptes
) {
}
