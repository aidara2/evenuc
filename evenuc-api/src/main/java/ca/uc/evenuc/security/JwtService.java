package ca.uc.evenuc.security;

import ca.uc.evenuc.entity.Utilisateur;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Cree et lit les jetons JWT. */
@Service
public class JwtService {

    private final SecretKey cle;
    private final long dureeMs;

    /** La cle secrete vient de la variable JWT_SECRET (fichier .env), jamais du code. */
    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-ms}") long dureeMs) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("JWT_SECRET doit contenir au moins 32 caractères");
        }
        this.cle = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.dureeMs = dureeMs;
    }

    /** Cree un jeton qui contient l'id de l'utilisateur (subject) et son role. */
    public String genererJeton(Utilisateur u) {
        Date maintenant = new Date();
        return Jwts.builder()
                .subject(String.valueOf(u.getId()))
                .claim("role", u.getRole().name())
                .issuedAt(maintenant)
                .expiration(new Date(maintenant.getTime() + dureeMs))
                .signWith(cle)
                .compact();
    }

    /** Verifie la signature et la date d'expiration. Lance une exception si le jeton est invalide. */
    public Claims lireJeton(String jeton) {
        return Jwts.parser()
                .verifyWith(cle)
                .build()
                .parseSignedClaims(jeton)
                .getPayload();
    }
}
