package ma.ensias.livrables.dto.encadrant;

import ma.ensias.livrables.domain.Issue;

import java.time.Instant;

/** Vue d'une issue signalee sur un groupe supervise. */
public record IssueDto(
        String id,
        String titre,
        String description,
        String type,
        String priorite,
        String statut,
        String groupeNom,
        String declarant,
        Instant dateCreation,
        Instant dateResolution
) {
    public static IssueDto from(Issue i) {
        return new IssueDto(
                i.getId(),
                i.getTitre(),
                i.getDescription(),
                i.getType(),
                i.getPriorite() != null ? i.getPriorite().name() : null,
                i.getStatut() != null ? i.getStatut().name() : null,
                i.getProjet() != null ? i.getProjet().getNom() : null,
                i.getDeclarant() != null
                        ? i.getDeclarant().getPrenom() + " " + i.getDeclarant().getNom()
                        : null,
                i.getDateCreation(),
                i.getDateResolution()
        );
    }
}
