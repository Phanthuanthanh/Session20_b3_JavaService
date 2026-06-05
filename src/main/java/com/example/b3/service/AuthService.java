package com.example.b3.service;

import com.example.b3.entity.AppUser;
import com.example.b3.entity.UserToken;
import com.example.b3.repository.AppUserRepository;
import com.example.b3.repository.UserTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final UserTokenRepository userTokenRepository;
    private final JwtService jwtService;

    @Transactional
    public Map<String, String> login(String username, String password) {
        AppUser user = appUserRepository.findByUsername(username)
                .filter(u -> u.getPassword().equals(password))
                .orElseThrow(() -> new RuntimeException("Thong tin dang nhap khong chinh xac"));

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        revokeAllUserSessions(user.getId());

        userTokenRepository.save(UserToken.builder()
                .user(user)
                .refreshToken(refreshToken)
                .isExpired(false)
                .isRevoked(false)
                .build());

        return Map.of("accessToken", accessToken, "refreshToken", refreshToken);
    }

    @Transactional
    public Map<String, String> refresh(String refreshToken) {
        UserToken tokenEntity = userTokenRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh Token khong ton tai"));

        if (tokenEntity.isRevoked() || tokenEntity.isExpired()) {
            throw new RuntimeException("Refresh Token da bi thu hoi hoac het han");
        }

        String newAccessToken = jwtService.generateAccessToken(tokenEntity.getUser());
        return Map.of("accessToken", newAccessToken);
    }

    @Transactional
    public void logout(String username) {
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User khong ton tai"));
        revokeAllUserSessions(user.getId());
    }

    private void revokeAllUserSessions(Long userId) {
        List<UserToken> activeTokens = userTokenRepository.findAllByUser_IdAndIsRevokedFalseAndIsExpiredFalse(userId);
        if (activeTokens.isEmpty()) return;

        List<UserToken> revokedTokens = activeTokens.stream()
                .peek(token -> {
                    token.setExpired(true);
                    token.setRevoked(true);
                })
                .collect(Collectors.toList());

        userTokenRepository.saveAll(revokedTokens);
    }
}