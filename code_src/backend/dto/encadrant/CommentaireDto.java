package ma.ensias.livrables.dto.encadrant;

import ma.ensias.livrables.domain.Commentaire;

import java.time.Instant;

/** Vue d'un commentaire laisse par un encadrant sur une soumission. */
public record CommentaireDto(
        String id,
        String contenu,
        String auteur,
        Instant dateCreation
) {
    public static CommentaireDto from(Commentaire c) {
        return new CommentaireDto(
                c.getId(),
                c.getContenu(),
                c.getEncadrant() != null
                        ? c.getEncadrant().getPrenom() + " " + c.getEncadrant().getNom()
                        : null,
                c.getDateCreation()
        );
    }
}
