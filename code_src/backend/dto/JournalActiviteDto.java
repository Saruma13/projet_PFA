package ma.ensias.livrables.dto;

import ma.ensias.livrables.domain.JournalActivite;
import ma.ensias.livrables.domain.Utilisateur;

import java.time.Instant;

/**
 * Vue d'une entree du journal d'activite (tracabilite) : qui a fait quoi
 * et quand.
 */
public record JournalActiviteDto(
        String id,
        String action,
        String details,
        Instant date,
        String utilisateurNomComplet,
        String utilisateurEmail,
        String role
) {
    public static JournalActiviteDto from(JournalActivite j) {
        Utilisateur u = j.getUtilisateur();
        return new JournalActiviteDto(
                j.getId(),
                j.getAction(),
                j.getDetails(),
                j.getDate(),
                u != null ? (u.getPrenom() + " " + u.getNom()) : "Systeme / anonyme",
                u != null ? u.getEmail() : null,
                (u != null && u.getRole() != null) ? u.getRole().name() : null);
    }
}
