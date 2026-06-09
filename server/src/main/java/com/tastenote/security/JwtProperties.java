package com.tastenote.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "tastenote.jwt")
public record JwtProperties(String secret, long ttlSeconds) {
}
