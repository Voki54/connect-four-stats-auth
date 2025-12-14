package com.example.authservice.security;

import com.example.authservice.models.TypeToken;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtil {

    private final JwtProperties props;

    public JwtUtil(JwtProperties props) {
        this.props = props;
    }

    private SecretKey getKey(String base64) {
        byte[] decoded = Base64.getDecoder().decode(base64);
        return Keys.hmacShaKeyFor(decoded);
    }

    // Генерация токена доступа
    public String generateAccessToken(String email) {
        SecretKey key = getKey(props.getSecret().getAccess());
        Instant now = Instant.now();
        Instant expiration = now.plusMillis(props.getAccessExpirationMs());

        return Jwts.builder()
                .subject(email)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    // Проверка валидности токена

    public boolean validateToken(String token, TypeToken typeToken) {
        try {
            parseToken(token, typeToken);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // TODO переименовать
    public boolean isTokenValid(String token, TypeToken typeToken, CustomUserDetails userDetails) {
        final String email = extractEmail(token, typeToken);
        return email.equals(userDetails.getUsername()) && validateToken(token, typeToken);
    }

    // Получение email из токена
    public String extractEmail(String token, TypeToken typeToken) {
        return parseToken(token, typeToken).getPayload().getSubject();
    }

    public Instant extractExpiration(String token, TypeToken typeToken) {
        return parseToken(token, typeToken).getPayload().getExpiration().toInstant();
    }

    private Jws<Claims> parseToken(String token, TypeToken typeToken) {
        SecretKey key;

        if (typeToken == TypeToken.ACCESS) {
            key = getKey(props.getSecret().getAccess());
        } else {
            key = getKey(props.getSecret().getRefresh());
        }

        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
    }

    //TODO иметь один метод для разных токенов?
    public String generateRefreshToken(String email) {
        SecretKey key = getKey(props.getSecret().getRefresh());
        Instant now = Instant.now();
        Instant expiration = now.plusMillis(props.getRefreshExpirationMs());

        return Jwts.builder()
                .subject(email)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }
}
