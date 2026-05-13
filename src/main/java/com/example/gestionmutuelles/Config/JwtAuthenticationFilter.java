package com.example.gestionmutuelles.Config;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider, UserRepository userRepository) {
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        System.out.println(">>> JWT Filter: " + method + " " + path);

        // Skip JWT filter pour les routes publiques
        if (path.startsWith("/api/v1/auth/") || path.startsWith("/api/public/")) {
            System.out.println(">>> Route publique, skip JWT");
            filterChain.doFilter(request, response);
            return;
        }

        String token = getJwtFromRequest(request);
        System.out.println(">>> Token présent: " + (token != null ? "OUI" : "NON"));

        if (token != null) {
            // Vérifier si le token est valide
            String validationResult = tokenProvider.validateTokenWithReason(token);

            if (validationResult == null) {
                // Token valide
                try {
                    UUID userId = tokenProvider.getUserIdFromToken(token);
                    System.out.println(">>> User ID du token: " + userId);

                    // Déterminer le type de token
                    String tokenType = tokenProvider.getTokenType(token);
                    System.out.println(">>> Token type: " + tokenType);

                    // Pour tokens adhérents mobiles, on ne charge pas d'User
                    if ("ADHERENT".equals(tokenType)) {
                        System.out
                                .println(">>> ✅ Token adhérent mobile détecté - authentification acceptée (sans User)");
                        // Créer une authentification dans le SecurityContext pour que Spring Security
                        // accepte la requête
                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                userId.toString(), // principal: l'ID de l'adhérent
                                null, // credentials: aucun
                                java.util.List.of()); // authorities: pas d'autorité requise

                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        System.out.println(">>> ✅ Authentification ADHERENT créée dans SecureContext");
                        filterChain.doFilter(request, response);
                        return;
                    }

                    // Charger l'utilisateur avec son rôle via JOIN FETCH (pour les autres tokens)
                    Optional<User> userOpt = userRepository.findByIdWithRole(userId);
                    if (userOpt.isPresent()) {
                        User user = userOpt.get();
                        System.out.println(">>> User trouvé: " + user.getUsername() + ", Role: "
                                + (user.getRole() != null ? user.getRole().getNom() : "NULL"));

                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                user,
                                null,
                                tokenProvider.getAuthorities(user));

                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    } else {
                        System.err.println("❌ User NON TROUVÉ avec ID: " + userId);
                    }
                } catch (Exception ex) {
                    System.err.println("❌ Erreur authentification JWT: " + ex.getMessage());
                    logger.error("Impossible d'authentifier l'utilisateur via JWT", ex);
                }
            } else {
                // Token invalide ou expiré - renvoyer 401 avec détails
                System.out.println(">>> Token invalide: " + validationResult);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                response.getWriter().write(String.format(
                        "{\"success\":false,\"error\":\"INVALID_TOKEN\",\"message\":\"%s\",\"code\":401}",
                        validationResult));
                return; // Ne pas continuer le filtre
            }
        }

        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
