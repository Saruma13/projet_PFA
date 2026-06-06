package ma.ensias.livrables.dto.encadrant;

import java.util.List;

/** Detail d'un groupe pour l'encadrant : membres, projet et soumissions. */
public record GroupeDetailDto(
        String id,
        String nom,
        String description,
        String statut,
        List<MembreDto> membres,
        List<SoumissionDto> soumissions
) {
}
