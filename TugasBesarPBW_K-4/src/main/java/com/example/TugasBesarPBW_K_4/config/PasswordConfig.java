package com.example.TugasBesarPBW_K_4.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Default strength is 10; you can pass a value between 4 and 31 (e.g., 12)
        return new BCryptPasswordEncoder();
    }
}
