package ma.ensias.livrables.dto.admin;

import ma.ensias.livrables.domain.Promotion;

/** Vue d'une promotion. */
public record PromotionDto(String id, String libelle, Integer anneeAcademique) {
    public static PromotionDto from(Promotion p) {
        return new PromotionDto(p.getId(), p.getLibelle(), p.getAnneeAcademique());
    }
}
