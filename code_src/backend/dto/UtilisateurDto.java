package ma.ensias.livrables.dto;

import ma.ensias.livrables.domain.Utilisateur;
import ma.ensias.livrables.domain.enums.Role;

/** Representation publique d'un utilisateur (sans le hash du mot de passe). */
public record UtilisateurDto(
        String id,
        String email,
        String nom,
        String prenom,
        Role role,
        boolean actif,
        boolean doitChangerMotDePasse,
        String promotionId,
        String promotionLibelle
) {
    public static UtilisateurDto from(Utilisateur u) {
        return new UtilisateurDto(
                u.getId(),
                u.getEmail(),
                u.getNom(),
                u.getPrenom(),
                u.getRole(),
                u.isActif(),
                u.isDoitChangerMotDePasse(),
                u.getPromotion() != null ? u.getPromotion().getId() : null,
                u.getPromotion() != null ? u.getPromotion().getLibelle() : null
        );
    }
}
