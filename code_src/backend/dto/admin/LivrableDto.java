package ma.ensias.livrables.dto.admin;

import ma.ensias.livrables.domain.LivrableAttendu;

import java.time.LocalDate;

/** Vue d'un livrable attendu. */
public record LivrableDto(
        String id,
        String nom,
        LocalDate dateLancement,
        LocalDate dateLimite,
        String typesFichierAcceptes,
        String projetId,
        String projetNom
) {
    public static LivrableDto from(LivrableAttendu l) {
        return new LivrableDto(
                l.getId(),
                l.getNom(),
                l.getDateLancement(),
                l.getDateLimite(),
                l.getTypesFichierAcceptes(),
                l.getProjet() != null ? l.getProjet().getId() : null,
                l.getProjet() != null ? l.getProjet().getNom() : null
        );
    }
}
