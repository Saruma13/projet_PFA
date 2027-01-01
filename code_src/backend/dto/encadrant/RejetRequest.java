package ma.ensias.livrables.dto.encadrant;

import jakarta.validation.constraints.NotBlank;

/** Motif de rejet d'une soumission (demande de correction). */
public record RejetRequest(
        @NotBlank(message = "Le motif de rejet est obligatoire.")
        String motif
) {
}
