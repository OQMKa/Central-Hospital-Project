package com.centralhospital.auth.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.centralhospital.auth.entity.RefreshToken;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
	 Optional<RefreshToken> findByTokenHashAndRevokedFalse(String tokenHash);
	    void deleteByUserId(UUID userId);
}
