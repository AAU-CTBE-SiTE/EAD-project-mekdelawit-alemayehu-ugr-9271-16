package com.site.ketero.auth.token;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ketero.jwt")
public record JwtProperties(String secret, Duration expiration) {
}