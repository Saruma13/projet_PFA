package ma.ensias.livrables.controller;

import jakarta.validation.Valid;
import ma.ensias.livrables.dto.ChangePasswordRequest;
import ma.ensias.livrables.dto.LoginRequest;
import ma.ensias.livrables.dto.LoginResponse;
import ma.ensias.livrables.dto.PremierMotDePasseRequest;
import ma.ensias.livrables.dto.UtilisateurDto;
import ma.ensias.livrables.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Endpoints d'authentification.
 * Cas d'usage UML : "S'authentifier (email + mot de passe)" et "changer mot de passe".
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Connexion : renvoie un JWT et le profil utilisateur. */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /** Profil de l'utilisateur actuellement connecte. */
    @GetMapping("/me")
    public ResponseEntity<UtilisateurDto> me(Authentication authentication) {
        return ResponseEntity.ok(authService.profilCourant(authentication.getName()));
    }

    /** Changement de mot de passe de l'utilisateur connecte. */
    @PostMapping("/changer-mot-de-passe")
    public ResponseEntity<Map<String, String>> changerMotDePasse(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {
        authService.changerMotDePasse(authentication.getName(), request);
        return ResponseEntity.ok(Map.of("message", "Mot de passe modifie avec succes."));
    }

    /** Premier changement de mot de passe (apres connexion initiale). */
    @PostMapping("/premier-mot-de-passe")
    public ResponseEntity<Map<String, String>> premierMotDePasse(
            Authentication authentication,
            @Valid @RequestBody PremierMotDePasseRequest request) {
        authService.definirPremierMotDePasse(authentication.getName(), request);
        return ResponseEntity.ok(Map.of("message", "Mot de passe defini avec succes."));
    }
}
