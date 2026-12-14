package com.mockforge.config;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig {
    private final List<String> allowedOrigins;

    public WebConfig(@Value("${mockforge.cors.allowed-origins:*}") String allowedOrigins) {
        this.allowedOrigins = CorsAllowOrigin.parseAllowed(allowedOrigins);
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        List<String> origins = allowedOrigins;
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                var mapping = registry.addMapping("/**").allowedMethods("*").allowedHeaders("*");
                if (CorsAllowOrigin.allowsAny(origins)) {
                    mapping.allowedOriginPatterns("*");
                } else {
                    mapping.allowedOrigins(origins.toArray(String[]::new));
                }
            }
        };
    }
}
