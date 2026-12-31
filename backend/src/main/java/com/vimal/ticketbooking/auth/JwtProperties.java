package com.vimal.ticketbooking.auth;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

// Bound from app.jwt.* in application.yml.
@ConfigurationProperties("app.jwt")
public record JwtProperties(String secret, @DefaultValue("1h") Duration ttl) {
}
