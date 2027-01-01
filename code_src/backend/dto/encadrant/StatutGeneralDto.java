package ma.ensias.livrables.dto.encadrant;

/**
 * Donnees du graphique "Statut general" (camembert) exprimees en pourcentages :
 * livrables corriges/valides, a reviser, et part des issues ouvertes.
 */
public record StatutGeneralDto(
        double corrige,
        double aReviser,
        double issues
) {
}
