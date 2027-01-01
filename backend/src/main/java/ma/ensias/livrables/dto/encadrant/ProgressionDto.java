package ma.ensias.livrables.dto.encadrant;

import java.util.List;

/**
 * Donnees du graphique "Progression par groupe" :
 * pour chaque groupe, le nombre de livrables valides, corriges et non soumis.
 */
public record ProgressionDto(
        List<String> groupes,
        List<Integer> valide,
        List<Integer> corrige,
        List<Integer> pasSoumis
) {
}
