package ca.uc.evenuc.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Filtre execute AVANT les controleurs : lit l'en-tete "Authorization: Bearer <jeton>".
 * Si le jeton est valide, l'utilisateur est considere comme connecte pour cette requete.
 * Sinon, il reste anonyme et Spring Security repondra 401 sur les routes protegees.
 * (Il est cree dans SecurityConfig, pas avec @Component, pour ne pas etre execute deux fois.)
 */
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requete, HttpServletResponse reponse,
                                    FilterChain chaine) throws ServletException, IOException {
        String entete = requete.getHeader("Authorization");

        if (entete != null && entete.startsWith("Bearer ")) {
            String jeton = entete.substring(7);
            try {
                Claims claims = jwtService.lireJeton(jeton);
                Long idUtilisateur = Long.valueOf(claims.getSubject());
                String role = claims.get("role", String.class);

                // Le "principal" est simplement l'id de l'utilisateur connecte.
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        idUtilisateur, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (JwtException | IllegalArgumentException e) {
                // Jeton expire, falsifie ou mal forme : on ne connecte personne.
                SecurityContextHolder.clearContext();
            }
        }

        chaine.doFilter(requete, reponse);
    }
}
