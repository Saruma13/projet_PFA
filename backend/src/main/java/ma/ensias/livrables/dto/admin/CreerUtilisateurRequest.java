package ma.ensias.livrables.dto.admin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Creation d'un encadrant ou d'un etudiant par l'administrateur.
 * - promotionId / projetId : surtout utiles pour les etudiants.
 * - groupesIds : groupes (projets) encadres, surtout utiles pour les encadrants.
 */
public record CreerUtilisateurRequest(
        @NotBlank(message = "Le nom est obligatoire.")
        String nom,

        @NotBlank(message = "Le prenom est obligatoire.")
        String prenom,

        @NotBlank(message = "L'email est obligatoire.")
        @Email(message = "Format d'email invalide.")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire.")
        @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caracteres.")
        String motDePasse,

        String promotionId,
        String projetId,
        List<String> groupesIds
) {
}
