package ma.ensias.livrables.dto.admin;

import ma.ensias.livrables.domain.Projet;

/** Vue d'un groupe (projet) avec son encadrant et sa promotion. */
public record GroupeDto(
        String id,
        String nom,
        String description,
        String statut,
        String promotionId,
        String promotionLibelle,
        String encadrantId,
        String encadrantNomComplet
) {
    public static GroupeDto from(Projet p) {
        return new GroupeDto(
                p.getId(),
                p.getNom(),
                p.getDescription(),
                p.getStatut() != null ? p.getStatut().name() : null,
                p.getPromotion() != null ? p.getPromotion().getId() : null,
                p.getPromotion() != null ? p.getPromotion().getLibelle() : null,
                p.getEncadrant() != null ? p.getEncadrant().getId() : null,
                p.getEncadrant() != null
                        ? p.getEncadrant().getPrenom() + " " + p.getEncadrant().getNom()
                        : null
        );
    }
}
