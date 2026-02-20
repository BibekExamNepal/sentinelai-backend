package com.authservices.Services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class JwtService {

    private static final long ACCESS_TOKEN_EXPIRATION = 900_000;
    private static final long REFRESH_TOKEN_EXPIRATION = 604_800_000;
    private static final String SECRET_KEY_STRING =
            "af60addca9ea3e3c099551e1b6576c9966dce0a33de879dd7e160f86dbd872ca236d6e9ee66fb6e30039fe7c345324a10f3d0741b0600fa7a45df4c6691eff4f4209767ed39f51e37717d8feecd5dd14fc34ebe619e6a29ae91d9ffe134cb5718bec0b3680d6ae7fc09e67763fe7c05d05d3ba69f47211163852633755b7f861132b0c98f8d7c1af9152d547408e676867a0a32fb525a4354180f5fb6b2dc23b5faa4155b8db63385f96259a90b6ee0e74a5b90a4f0f4fa96fafc296c64588b5c009b3829ae2e1d69a1cf7569b50a65fa553350495d18816f785f961c970c0a9cb9c8da25cc5e9fa4a3e9527a132d616b232d1ee21c3bf6dc8d9e3376e2e82c0";

    private final Logger logger = LoggerFactory.getLogger(JwtService.class);


    private SecretKey getSignInKey() {
        byte[] decode = Decoders.BASE64.decode(SECRET_KEY_STRING);
        return Keys.hmacShaKeyFor(decode);
    }


    public String generateAccessToken(Authentication authentication, Map<String, Object> extraClaims) {
        return Jwts.
                builder()
                .claims(extraClaims)
                .signWith(getSignInKey())
                .subject(authentication.getName())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_EXPIRATION))
                .compact();
    }

    public String generateAccessToken(Authentication authentication) {
        logger.info("Generating access token for user: {}", authentication.getName());
        return generateAccessToken(authentication, Map.of());
    }

    public @Nullable Claims extractAllClaims(String token) {
        try {
            return Jwts
                    .parser()
                    .verifyWith(getSignInKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            return null;
        }
    }

    public <T> @Nullable T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claims != null ? claimsResolver.apply(claims) : null;
    }

    public @Nullable String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public @Nullable Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public boolean isTokenExpired(String token) {
        Date expiration = extractExpiration(token);
        return expiration == null || expiration.before(new Date());
    }


    public boolean isTokenValid(String token, String username) {
        String tokenUsername = extractUsername(token);
        if (tokenUsername == null) {
            logger.warn("JWT validation failed: username missing");
            return false;
        }

        if (!tokenUsername.equals(username)) {
            logger.warn("JWT validation failed: username mismatch");
            return false;
        }

        if (isTokenExpired(token)) {
            logger.warn("JWT validation failed: token expired");
            return false;
        }
        return !isTokenExpired(token);
    }

    public String generateRefreshToken(Authentication authentication) {
        return Jwts.builder()
                .subject(authentication.getName())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_EXPIRATION))
                .signWith(getSignInKey())
                .compact();
    }

    public Date getExpiryDateFromToken(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public String getRefreshTokenHash(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    public Date getRefreshTokenExpiryDate(String token) {
        return extractClaim(token, Claims::getExpiration);
    }


}
