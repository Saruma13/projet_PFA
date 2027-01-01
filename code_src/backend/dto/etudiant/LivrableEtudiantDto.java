package ma.ensias.livrables.dto.etudiant;

import java.time.LocalDate;
import java.util.List;

/**
 * Un livrable attendu vu par l'etudiant : son intitule, sa date limite,
 * le statut courant (derive de la derniere soumission) et la liste des
 * versions deposees.
 */
public record LivrableEtudiantDto(
        String id,
        String nom,
        LocalDate dateLancement,
        LocalDate dateLimite,
        String typesFichierAcceptes,
        String statutCourant,
        List<SoumissionEtudiantDto> soumissions
) {
}
