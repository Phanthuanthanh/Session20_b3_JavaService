package com.example.b3.repository;

import com.example.b3.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByRefreshToken(String refreshToken);
    List<UserToken> findAllByUser_IdAndIsRevokedFalseAndIsExpiredFalse(Long userId);
    boolean existsByUser_UsernameAndIsRevokedFalseAndIsExpiredFalse(String username);
}