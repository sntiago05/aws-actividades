package com.santiago.product_api.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class UserService implements UserDetailsService {
    private final UserRepository users;
    private final PasswordEncoder passwords;

    UserService(UserRepository users, PasswordEncoder passwords) {
        this.users = users;
        this.passwords = passwords;
    }

    @Transactional
    public void register(String username, String email, String password) {
        createUser(username, email, password, Role.USER);
    }

    @Transactional
    public void initializeAdmin(@NotBlank @Size(max = 80) String username,
                                @NotBlank @Email @Size(max = 254) String email,
                                @NotBlank @Size(min = 12, max = 72) String password) {
        var existing = users.findByUsername(username);
        if (existing.isPresent()) {
            Assert.state(existing.get().isAdmin(), "ADMIN_USERNAME ya pertenece a una cuenta sin rol ADMIN.");
            return;
        }
        Assert.isTrue(password.getBytes(StandardCharsets.UTF_8).length <= 72,
                "ADMIN_PASSWORD admite hasta 72 bytes en UTF-8.");
        createUser(username, email, password, Role.ADMIN);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        return users.findByUsername(username).map(User::toUserDetails)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado."));
    }

    private void createUser(String username, String email, String password, Role role) {
        users.save(new User(username, email.toLowerCase(Locale.ROOT), passwords.encode(password), role));
    }
}
