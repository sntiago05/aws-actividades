package com.santiago.product_api.user;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Set;

@Entity
@Table(name = "users")
class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String username;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 60)
    private String passwordHash;

    @ElementCollection
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role_name", nullable = false, length = 16)
    private Set<Role> roles;

    @Column(nullable = false)
    private boolean enabled;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected User() {
    }

    User(String username, String email, String passwordHash, Role role) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.roles = Set.of(role);
        this.enabled = true;
        this.createdAt = Instant.now();
    }

    boolean isAdmin() {
        return roles.contains(Role.ADMIN);
    }

    org.springframework.security.core.userdetails.UserDetails toUserDetails() {
        return org.springframework.security.core.userdetails.User.withUsername(username)
                .password(passwordHash)
                .roles(roles.stream().map(Role::name).toArray(String[]::new))
                .disabled(!enabled)
                .build();
    }
}
