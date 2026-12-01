package com.santiago.product_api.auth;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwt;

    AuthService(AuthenticationManager authenticationManager, JwtService jwt) {
        this.authenticationManager = authenticationManager;
        this.jwt = jwt;
    }

    JwtService.TokenResponse login(String username, String password) {
        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(username, password));
        return jwt.issue(authentication);
    }
}
