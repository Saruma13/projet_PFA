package ma.ensias.livrables.dto;

/** Reponse renvoyee apres une connexion reussie. */
public record LoginResponse(
        String token,
        String typeToken,
        long expiresInMs,
        UtilisateurDto utilisateur
) {
    public static LoginResponse of(String token, long expiresInMs, UtilisateurDto utilisateur) {
        return new LoginResponse(token, "Bearer", expiresInMs, utilisateur);
    }
}
