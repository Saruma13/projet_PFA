package ma.ensias.livrables.dto.admin;

/** Ligne "Avancement par groupe" du tableau de bord. */
public record AvancementGroupeDto(
        String groupe,
        String encadrant,
        int pourcentage
) {
}
