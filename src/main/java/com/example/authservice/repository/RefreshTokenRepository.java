package com.example.authservice.repository;

import com.example.authservice.models.RefreshToken;
import com.example.authservice.models.UserAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByTokenHash(String token);
//    void deleteAllByUserAuth_AuthId(UUID userAuth);
    @Modifying
    @Transactional
    @Query("DELETE FROM RefreshToken r WHERE r.userAuth.authId = :authId")
    void deleteAllByUserAuthId(@Param("authId") UUID authId);
}

