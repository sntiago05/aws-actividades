package com.santiago.product_api.auth;

import com.santiago.product_api.user.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
class AuthController {
    private final UserService users;
    private final AuthService auth;

    AuthController(UserService users, AuthService auth) {
        this.users = users;
        this.auth = auth;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterRequest request) {
        validatePasswordLength(request.password());
        users.register(request.username(), request.email(), request.password());
    }

    @PostMapping("/login")
    public JwtService.TokenResponse login(@Valid @RequestBody LoginRequest request) {
        validatePasswordLength(request.password());
        return auth.login(request.username(), request.password());
    }

    private static void validatePasswordLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña admite hasta 72 bytes en UTF-8.");
        }
    }

    record RegisterRequest(@NotBlank @Size(max = 80) String username,
                           @NotBlank @Email @Size(max = 254) String email,
                           @NotBlank @Size(min = 12, max = 72) String password) {
    }

    record LoginRequest(@NotBlank @Size(max = 80) String username,
                        @NotBlank @Size(max = 72) String password) {
    }
}
