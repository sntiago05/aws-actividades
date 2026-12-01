package com.santiago.product_api.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class AdminInitializer {
    @Bean
    ApplicationRunner createInitialAdmin(UserService users,
                                        @Value("${app.admin.username}") String username,
                                        @Value("${app.admin.email}") String email,
                                        @Value("${app.admin.password}") String password) {
        return args -> {
            if (!password.isEmpty()) {
                users.initializeAdmin(username, email, password);
            }
        };
    }
}
