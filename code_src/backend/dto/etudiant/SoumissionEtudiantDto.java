package ma.ensias.livrables.dto.etudiant;

import ma.ensias.livrables.domain.SoumissionLivrable;
import ma.ensias.livrables.dto.encadrant.CommentaireDto;

import java.time.Instant;
import java.util.List;

/** Une soumission (version) deposee par l'etudiant, avec son statut et commentaires. */
public record SoumissionEtudiantDto(
        String id,
        Integer numeroVersion,
        Instant dateDepot,
        String statut,
        String motifRejet,
        String fichierUrl,
        List<CommentaireDto> commentaires
) {
    public static SoumissionEtudiantDto from(SoumissionLivrable s, List<CommentaireDto> commentaires) {
        return new SoumissionEtudiantDto(
                s.getId(),
                s.getNumeroVersion(),
                s.getDateDepot(),
                s.getStatut() != null ? s.getStatut().name() : null,
                s.getMotifRejet(),
                s.getFichierUrl(),
                commentaires
        );
    }
}
