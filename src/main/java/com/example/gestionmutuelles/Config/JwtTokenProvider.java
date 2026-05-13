package com.example.gestionmutuelles.Config;

import com.example.gestionmutuelles.Entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtTokenProvider {

    // Clé secrète depuis application.properties (CONSTANTE entre les redémarrages)
    private final SecretKey jwtSecret;

    // Durée de validité du token (ms)
    @Value("${jwt.expiration:10800000}")
    private long jwtExpirationInMs;

    public JwtTokenProvider(@Value("${jwt.secret}") String secretKey) {
        this.jwtSecret = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    // Générer un token JWT pour un utilisateur
    public String generateToken(User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationInMs);

        return Jwts.builder()
                .setSubject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole() != null ? user.getRole().getNom() : "")
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(jwtSecret) // plus besoin de passer l'algorithme ici
                .compact();
    }

    // Récupérer l'ID utilisateur depuis le token
    public UUID getUserIdFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(jwtSecret)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return UUID.fromString(claims.getSubject());
    }

    // Récupérer l'email depuis le token
    public String getEmailFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(jwtSecret)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.get("email", String.class);
    }

    // Récupérer le type de token (ADHERENT, USER, etc.)
    public String getTokenType(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(jwtSecret)
                .build()
                .parseClaimsJws(token)
                .getBody();
        String type = claims.get("type", String.class);
        return type != null ? type : "USER"; // Défaut = USER pour les anciens tokens sans type
    }

    // Valider le token
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(jwtSecret)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (SecurityException | MalformedJwtException | ExpiredJwtException | UnsupportedJwtException
                | IllegalArgumentException ex) {
            return false;
        }
    }

    // Valider le token avec raison détaillée (pour retourner au front)
    public String validateTokenWithReason(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(jwtSecret)
                    .build()
                    .parseClaimsJws(token);
            return null; // Token valide
        } catch (ExpiredJwtException ex) {
            return "Session expirée. Veuillez vous reconnecter.";
        } catch (MalformedJwtException ex) {
            return "Token invalide. Veuillez vous reconnecter.";
        } catch (SecurityException ex) {
            return "Signature du token invalide. Veuillez vous reconnecter.";
        } catch (UnsupportedJwtException ex) {
            return "Format de token non supporté. Veuillez vous reconnecter.";
        } catch (IllegalArgumentException ex) {
            return "Token vide ou mal formé. Veuillez vous reconnecter.";
        }
    }

    // Générer un token JWT pour un adhérent (sans rôle utilisateur)
    public String generateTokenForAdherent(UUID adherentId, String email, UUID mutuelleId) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationInMs);

        return Jwts.builder()
                .setSubject(adherentId.toString())
                .claim("email", email)
                .claim("mutuelleId", mutuelleId != null ? mutuelleId.toString() : null)
                .claim("type", "ADHERENT") // Identifie ce token comme étant pour un adhérent
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(jwtSecret)
                .compact();
    }

    // Convertir rôle en GrantedAuthority (Spring Security)
    public java.util.List<GrantedAuthority> getAuthorities(User user) {
        if (user.getRole() != null) {
            return java.util.List.of(() -> "ROLE_" + user.getRole().getNom());
        }
        return java.util.List.of();
    }
}
