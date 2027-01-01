package ma.ensias.livrables.dto.encadrant;

import ma.ensias.livrables.domain.Utilisateur;

/** Membre (etudiant) d'un groupe. */
public record MembreDto(String id, String nomComplet, String email) {
    public static MembreDto from(Utilisateur u) {
        return new MembreDto(u.getId(), u.getPrenom() + " " + u.getNom(), u.getEmail());
    }
}
