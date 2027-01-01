package ma.ensias.livrables.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensias.livrables.security.AppUserDetails;
import ma.ensias.livrables.service.JournalService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

/**
 * Tracabilite automatique : apres chaque requete modifiante (POST, PUT, PATCH,
 * DELETE) reussie sur l'API, enregistre dans le journal d'activite QUI a fait
 * QUOI et QUAND.
 *
 * Les evenements d'authentification (/api/auth/**) sont journalises
 * explicitement dans AuthService (l'utilisateur n'est pas encore dans le
 * contexte de securite au moment de la connexion).
 */
@Component
public class AuditInterceptor implements HandlerInterceptor {

    private static final Set<String> METHODES_MODIFIANTES =
            Set.of("POST", "PUT", "PATCH", "DELETE");

    private final JournalService journalService;

    public AuditInterceptor(JournalService journalService) {
        this.journalService = journalService;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        try {
            String methode = request.getMethod();
            String uri = request.getRequestURI();

            if (!METHODES_MODIFIANTES.contains(methode)) {
                return;
            }
            if (uri == null || !uri.startsWith("/api/") || uri.startsWith("/api/auth/")) {
                return;
            }

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !(auth.getPrincipal() instanceof AppUserDetails)) {
                return;
            }

            int statut = response.getStatus();
            String action = libelleAction(methode, uri);
            String details = methode + " " + uri + " -> HTTP " + statut;
            journalService.enregistrerParEmail(action, details, auth.getName());
        } catch (Exception e) {
            // La tracabilite ne doit jamais perturber la requete : on ignore.
        }
    }

    /** Produit un libelle lisible a partir de la methode HTTP et de l'URI. */
    private String libelleAction(String methode, String uri) {
        String verbe;
        switch (methode) {
            case "POST" -> verbe = "Creation";
            case "PUT", "PATCH" -> verbe = "Modification";
            case "DELETE" -> verbe = "Suppression";
            default -> verbe = methode;
        }

        String ressource;
        if (uri.contains("/promotions")) {
            ressource = "Promotion";
        } else if (uri.contains("/encadrants")) {
            ressource = "Compte encadrant";
        } else if (uri.contains("/etudiants")) {
            ressource = "Compte etudiant";
        } else if (uri.contains("/groupes")) {
            ressource = "Groupe";
        } else if (uri.contains("/livrables")) {
            ressource = "Livrable";
        } else if (uri.contains("/soumissions")) {
            ressource = "Soumission de livrable";
        } else if (uri.contains("/commentaires")) {
            ressource = "Commentaire";
        } else if (uri.contains("/issues")) {
            ressource = "Issue";
        } else if (uri.contains("/notifications")) {
            ressource = "Notification";
        } else {
            ressource = uri.replaceFirst("^/api/", "");
        }

        return verbe + " - " + ressource;
    }
}
