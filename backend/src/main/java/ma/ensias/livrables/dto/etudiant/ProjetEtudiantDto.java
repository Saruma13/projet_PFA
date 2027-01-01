package ma.ensias.livrables.dto.etudiant;

import ma.ensias.livrables.domain.Projet;

/** Vue du projet de l'etudiant (en-tete "Projet" de la maquette). */
public record ProjetEtudiantDto(
        String id,
        String titre,
        String description,
        String statut
) {
    public static ProjetEtudiantDto from(Projet p) {
        return new ProjetEtudiantDto(
                p.getId(),
                p.getNom(),
                p.getDescription(),
                p.getStatut() != null ? p.getStatut().name() : null
        );
    }
}
