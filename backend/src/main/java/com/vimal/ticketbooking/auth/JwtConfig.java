package com.vimal.ticketbooking.auth;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.util.StringUtils;

// The app signs its own tokens (HS256) and verifies them with the same secret key.
// The resource server picks up the JwtDecoder bean and checks every Bearer token with it.
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtConfig {

	// HS256 needs a key of at least 256 bits.
	private static final int MIN_KEY_BYTES = 32;

	private final SecretKey key;

	public JwtConfig(JwtProperties properties) {
		this.key = hmacKey(properties.secret());
	}

	@Bean
	JwtEncoder jwtEncoder() {
		return NimbusJwtEncoder.withSecretKey(key).algorithm(MacAlgorithm.HS256).build();
	}

	@Bean
	JwtDecoder jwtDecoder() {
		return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
	}

	// Fails at startup with a clear message, instead of at the first login.
	static SecretKey hmacKey(String secret) {
		if (!StringUtils.hasText(secret)) {
			throw new IllegalStateException(
					"JWT_SECRET is not set. Generate one with: openssl rand -base64 32");
		}

		byte[] bytes;
		try {
			bytes = Base64.getDecoder().decode(secret.strip());
		}
		catch (IllegalArgumentException ex) {
			throw new IllegalStateException(
					"JWT_SECRET must be Base64. Generate one with: openssl rand -base64 32", ex);
		}

		if (bytes.length < MIN_KEY_BYTES) {
			throw new IllegalStateException("JWT_SECRET must decode to at least " + MIN_KEY_BYTES
					+ " bytes for HS256, but it has " + bytes.length + ".");
		}
		return new SecretKeySpec(bytes, "HmacSHA256");
	}

}
