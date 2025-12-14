package com.example.authservice.service;

import com.example.authservice.models.RefreshToken;
import com.example.authservice.models.TypeToken;
import com.example.authservice.models.UserAuth;
import com.example.authservice.repository.RefreshTokenRepository;
import com.example.authservice.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository repository;
    private final JwtUtil jwtUtil;

    public String create(UserAuth userAuth) {
        String token = jwtUtil.generateRefreshToken(userAuth.getEmail());
        String tokenHash = hash(token);

        RefreshToken refreshToken = RefreshToken.builder()
                .userAuth(userAuth)
                .tokenHash(tokenHash)
                .expiresAt(jwtUtil.extractExpiration(token, TypeToken.REFRESH))
                .revoked(false)
                .build();

        repository.save(refreshToken);

        return token;
    }

    public RefreshToken verify(String token) {

        String tokenHash = hash(token);

        RefreshToken savedToken  = repository.findByTokenHash(hash(token))
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));

        if (savedToken.isRevoked()) {
            throw new BadCredentialsException("Refresh token revoked");
        }

        if (savedToken.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token expired");
        }

        if (!jwtUtil.validateToken(token, TypeToken.REFRESH)) {
            throw new BadCredentialsException("Invalid JWT");
        }

//        if (jwtUtil.isTokenValid(token, TypeToken.ACCESS, userDetails)) {
//            throw new BadCredentialsException("Invalid JWT");
//        }

        return savedToken;
    }

    public void revoke(RefreshToken token) {
        token.setRevoked(true);
    }

    public void revokeAll(UUID userId) {
        repository.deleteAllByUserAuthId(userId);
    }

    private String hash(String token) {
        return DigestUtils.sha256Hex(token);
    }
}

