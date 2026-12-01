package com.santiago.product_api.auth;

import com.santiago.product_api.security.JwtProperties;
import java.time.Instant;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
class JwtService {
    private static final String ROLE_PREFIX = "ROLE_";
    private static final JwsHeader HEADER = JwsHeader.with(MacAlgorithm.HS256).build();

    private final JwtEncoder encoder;
    private final JwtProperties jwt;

    JwtService(JwtEncoder encoder, JwtProperties jwt) {
        this.encoder = encoder;
        this.jwt = jwt;
    }

    TokenResponse issue(Authentication authentication) {
        var roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(role -> role.startsWith(ROLE_PREFIX))
                .map(role -> role.substring(ROLE_PREFIX.length()))
                .toList();
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder()
                .subject(authentication.getName())
                .issuer(jwt.issuer())
                .audience(List.of(jwt.audience()))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(jwt.expirationSeconds()))
                .claim("roles", roles)
                .build();
        String token = encoder.encode(JwtEncoderParameters.from(HEADER, claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", jwt.expirationSeconds());
    }

    record TokenResponse(String accessToken, String tokenType, long expiresIn) {
    }
}
