package com.bank.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // RESTful API 不需要
        http.csrf(AbstractHttpConfigurer::disable);

        // XSS 防護 Header
        http.headers(headers -> {
            headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin);
            headers.xssProtection(xss -> xss.headerValue(
                    XXssProtectionHeaderWriter.HeaderValue.ENABLED_MODE_BLOCK
            ));
        });

        // 放行所有 API 與 Swagger 路徑
        http.authorizeHttpRequests(auth -> {
            auth.requestMatchers("/api/**", "/swagger-ui/**", "/docs/**", "/v3/api-docs/**").permitAll();
            auth.anyRequest().permitAll();
        });

        return http.build();
    }
}
