package ma.ensias.livrables.dto.admin;

/** Statistiques affichees sur le tableau de bord administrateur. */
public record DashboardStatsDto(
        long etudiants,
        long encadrants,
        long projetsActifs,
        long enAttente,
        long enRetard,
        long valides
) {
}
