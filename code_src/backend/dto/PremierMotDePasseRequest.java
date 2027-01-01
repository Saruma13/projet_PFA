package ma.ensias.livrables.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Premier changement de mot de passe (apres une connexion avec le mot de passe
 * initial fourni par l'administrateur). On ne demande pas l'ancien mot de passe :
 * l'utilisateur vient de s'authentifier avec, et son token le prouve.
 */
public record PremierMotDePasseRequest(
        @NotBlank(message = "Le nouveau mot de passe est obligatoire.")
        @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères.")
        String nouveauMotDePasse,

        @NotBlank(message = "La confirmation est obligatoire.")
        String confirmation
) {
}
