package ma.ensias.livrables.dto.encadrant;

import jakarta.validation.constraints.NotBlank;

/** Contenu d'un commentaire ajoute par l'encadrant sur une soumission. */
public record CommentaireRequest(
        @NotBlank(message = "Le commentaire ne peut pas etre vide.")
        String contenu
) {
}
