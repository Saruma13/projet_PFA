package ma.ensias.livrables.dto;

import ma.ensias.livrables.domain.LivrableAttendu;

import java.time.LocalDate;

/** Echeance d'un livrable affichee dans le calendrier. */
public record EcheanceDto(
        String livrableId,
        String titre,
        String groupeNom,
        LocalDate dateLimite
) {
    public static EcheanceDto from(LivrableAttendu l) {
        return new EcheanceDto(
                l.getId(),
                l.getNom(),
                l.getProjet() != null ? l.getProjet().getNom() : null,
                l.getDateLimite()
        );
    }
}
