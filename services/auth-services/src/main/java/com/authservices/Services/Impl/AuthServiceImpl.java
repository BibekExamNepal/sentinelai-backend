package com.authservices.Services.Impl;

import com.authservices.Dto.Request.LoginRequest;
import com.authservices.Dto.Response.LoginResponse;
import com.authservices.Dto.Response.UserResponse;
import com.authservices.Entity.RefreshToken;
import com.authservices.Entity.User;
import com.authservices.Repository.RefreshTokenRepository;
import com.authservices.Repository.UserRepository;
import com.authservices.Services.AuthService;
import com.authservices.Services.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.Date;
import java.util.Map;
import java.util.List;

@RequiredArgsConstructor
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public LoginResponse login(LoginRequest request) {
        // 1️⃣ Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        logger.debug("User found: {}", user.getEmail());

        // 2️⃣ Authenticate
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        logger.debug("Authentication success: {}", authentication.isAuthenticated());

        // 3️⃣ Extract roles for claims
        List<String> roles = user.getRoles()
                .stream()
                .map(role -> role.getRole().name())
                .toList();
        logger.debug("User roles: {}", roles);

        // 4️⃣ Generate access token with roles
        String token = jwtService.generateAccessToken(authentication, Map.of("roles", roles));
        logger.debug("Generated JWT Access Token: {}", token);

        // 5️⃣ Revoke old refresh tokens
        List<RefreshToken> activeTokens = refreshTokenRepository.findAllByUserAndRevokedFalse(user);
        activeTokens.forEach(t -> t.setRevoked(true));
        refreshTokenRepository.saveAll(activeTokens);
        logger.debug("Revoked {} old refresh tokens", activeTokens.size());

        // 6️⃣ Generate new refresh token
        String refreshToken = jwtService.generateRefreshToken(authentication);
        RefreshToken newToken = RefreshToken.builder()
                .tokenHash(refreshToken)
                .expiresAt(jwtService.getExpiryDateFromToken(refreshToken).toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime())
                .user(user)
                .revoked(false)
                .build();
        refreshTokenRepository.save(newToken);
        logger.debug("Saved new refresh token: {}", refreshToken);

        // 7️⃣ Return response
        Date expiresIn = jwtService.getExpiryDateFromToken(token);

        return LoginResponse.builder()
                .accessToken(token)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .build();
    }

    @Override
    public UserResponse getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        logger.debug("Authentication: {}", authentication);

        if (authentication == null || !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            throw new BadCredentialsException("User not authenticated");
        }

        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        return UserResponse.convertToUserResponse(user);
    }

    @Override
    public void setJwtCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie("token", token);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setMaxAge(24 * 60 * 60); // 1 day
        response.addCookie(cookie);
        logger.debug("JWT cookie set");
    }
}