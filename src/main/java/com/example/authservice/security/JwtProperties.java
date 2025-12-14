package com.example.authservice.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    private Secrets secret = new Secrets();
    private long accessExpirationMs;
    private long refreshExpirationMs;

    @Data
    public static class Secrets {
        private String access;
        private String refresh;
    }
}
