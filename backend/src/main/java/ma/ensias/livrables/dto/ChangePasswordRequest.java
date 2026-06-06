package ma.ensias.livrables.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corps de la requete POST /api/auth/changer-mot-de-passe. */
public record ChangePasswordRequest(
        @NotBlank(message = "Le mot de passe actuel est obligatoire.")
        String motDePasseActuel,

        @NotBlank(message = "Le nouveau mot de passe est obligatoire.")
        @Size(min = 8, message = "Le nouveau mot de passe doit contenir au moins 8 caracteres.")
        String nouveauMotDePasse
) {
}
