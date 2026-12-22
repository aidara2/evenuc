package ca.uc.evenuc.service;

import ca.uc.evenuc.dto.ConnexionRequest;
import ca.uc.evenuc.dto.ConnexionResponse;
import ca.uc.evenuc.dto.InscriptionCompteRequest;
import ca.uc.evenuc.dto.UtilisateurDto;
import ca.uc.evenuc.entity.Utilisateur;
import ca.uc.evenuc.exception.ApiException;
import ca.uc.evenuc.repository.UtilisateurRepository;
import ca.uc.evenuc.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creation de compte, connexion et profil. */
@Service
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UtilisateurDto inscrire(InscriptionCompteRequest req) {
        String courriel = req.courriel().trim().toLowerCase();
        if (utilisateurRepository.existsByCourriel(courriel)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ce courriel est déjà utilisé");
        }
        Utilisateur u = new Utilisateur();
        u.setNom(req.nom().trim());
        u.setCourriel(courriel);
        u.setMotDePasse(passwordEncoder.encode(req.motDePasse())); // hachage BCrypt
        u.setRole(req.role());
        return versDto(utilisateurRepository.save(u));
    }

    public ConnexionResponse connecter(ConnexionRequest req) {
        String courriel = req.courriel().trim().toLowerCase();
        Utilisateur u = utilisateurRepository.findByCourriel(courriel)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Courriel ou mot de passe invalide"));

        // On compare le mot de passe recu avec le hache BCrypt de la BD
        if (!passwordEncoder.matches(req.motDePasse(), u.getMotDePasse())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Courriel ou mot de passe invalide");
        }
        String jeton = jwtService.genererJeton(u);
        return new ConnexionResponse(jeton, "Bearer", u.getNom(), u.getRole().name());
    }

    public UtilisateurDto moi(Long idUtilisateur) {
        return versDto(trouverUtilisateur(idUtilisateur));
    }

    public Utilisateur trouverUtilisateur(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable"));
    }

    private UtilisateurDto versDto(Utilisateur u) {
        return new UtilisateurDto(u.getId(), u.getNom(), u.getCourriel(), u.getRole().name());
    }
}
