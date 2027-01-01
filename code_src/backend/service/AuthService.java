package ma.ensias.livrables.service;

import ma.ensias.livrables.domain.Utilisateur;
import ma.ensias.livrables.dto.ChangePasswordRequest;
import ma.ensias.livrables.dto.LoginRequest;
import ma.ensias.livrables.dto.LoginResponse;
import ma.ensias.livrables.dto.PremierMotDePasseRequest;
import ma.ensias.livrables.dto.UtilisateurDto;
import ma.ensias.livrables.repository.UtilisateurRepository;
import ma.ensias.livrables.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

/**
 * Logique metier de l'authentification : connexion (JWT) et changement
 * de mot de passe.
 */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UtilisateurRepository utilisateurRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final JournalService journalService;

    public AuthService(AuthenticationManager authenticationManager,
                       UtilisateurRepository utilisateurRepository,
                       JwtService jwtService,
                       PasswordEncoder passwordEncoder,
                       JournalService journalService) {
        this.authenticationManager = authenticationManager;
        this.utilisateurRepository = utilisateurRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.journalService = journalService;
    }

    /** Authentifie l'utilisateur et renvoie un JWT + ses informations. */
    public LoginResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.motDePasse()));
        } catch (DisabledException e) {
            throw new ResponseStatusException(UNAUTHORIZED, "Ce compte est désactivé.");
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(UNAUTHORIZED, "Email ou mot de passe incorrect.");
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(UNAUTHORIZED, "Échec de l'authentification.");
        }

        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Utilisateur introuvable."));

        String token = jwtService.generateToken(utilisateur);
        journalService.enregistrer("Connexion", "Connexion reussie a la plateforme.", utilisateur);
        return LoginResponse.of(token, jwtService.getExpirationMs(), UtilisateurDto.from(utilisateur));
    }

    /** Change le mot de passe de l'utilisateur connecte. */
    @Transactional
    public void changerMotDePasse(String email, ChangePasswordRequest request) {
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Utilisateur introuvable."));

        if (!passwordEncoder.matches(request.motDePasseActuel(), utilisateur.getMotDePasseHash())) {
            throw new ResponseStatusException(BAD_REQUEST, "Le mot de passe actuel est incorrect.");
        }
        if (passwordEncoder.matches(request.nouveauMotDePasse(), utilisateur.getMotDePasseHash())) {
            throw new ResponseStatusException(BAD_REQUEST,
                    "Le nouveau mot de passe doit être différent de l'ancien.");
        }

        utilisateur.setMotDePasseHash(passwordEncoder.encode(request.nouveauMotDePasse()));
        utilisateur.setDoitChangerMotDePasse(false);
        utilisateurRepository.save(utilisateur);
        journalService.enregistrer("Modification - Mot de passe",
                "Changement de mot de passe depuis le profil.", utilisateur);
    }

    /**
     * Premier changement de mot de passe (apres connexion initiale).
     * Ne demande pas l'ancien mot de passe, mais verifie la confirmation et
     * leve l'indicateur "doitChangerMotDePasse".
     */
    @Transactional
    public void definirPremierMotDePasse(String email, PremierMotDePasseRequest request) {
        if (!request.nouveauMotDePasse().equals(request.confirmation())) {
            throw new ResponseStatusException(BAD_REQUEST, "Les deux mots de passe ne correspondent pas.");
        }
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Utilisateur introuvable."));

        if (passwordEncoder.matches(request.nouveauMotDePasse(), utilisateur.getMotDePasseHash())) {
            throw new ResponseStatusException(BAD_REQUEST,
                    "Le nouveau mot de passe doit être différent du mot de passe initial.");
        }

        utilisateur.setMotDePasseHash(passwordEncoder.encode(request.nouveauMotDePasse()));
        utilisateur.setDoitChangerMotDePasse(false);
        utilisateurRepository.save(utilisateur);
        journalService.enregistrer("Modification - Premier mot de passe",
                "Definition du mot de passe a la premiere connexion.", utilisateur);
    }

    /** Renvoie le profil de l'utilisateur connecte. */
    public UtilisateurDto profilCourant(String email) {
        return utilisateurRepository.findByEmailIgnoreCase(email)
                .map(UtilisateurDto::from)
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Utilisateur introuvable."));
    }
}
