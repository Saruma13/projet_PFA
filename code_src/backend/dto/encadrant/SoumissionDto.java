package ma.ensias.livrables.dto.encadrant;

import ma.ensias.livrables.domain.SoumissionLivrable;

import java.time.Instant;
import java.util.List;

/** Une soumission de livrable affichee dans le tableau du groupe. */
public record SoumissionDto(
        String id,
        String livrableNom,
        String etudiantNomComplet,
        Integer numeroVersion,
        Instant dateDepot,
        String statut,
        String fichierUrl,
        String motifRejet,
        List<CommentaireDto> commentaires
) {
    public static SoumissionDto from(SoumissionLivrable s) {
        return from(s, List.of());
    }

    public static SoumissionDto from(SoumissionLivrable s, List<CommentaireDto> commentaires) {
        return new SoumissionDto(
                s.getId(),
                s.getLivrableAttendu() != null ? s.getLivrableAttendu().getNom() : null,
                s.getEtudiant() != null
                        ? s.getEtudiant().getPrenom() + " " + s.getEtudiant().getNom()
                        : null,
                s.getNumeroVersion(),
                s.getDateDepot(),
                s.getStatut() != null ? s.getStatut().name() : null,
                s.getFichierUrl(),
                s.getMotifRejet(),
                commentaires
        );
    }
}
