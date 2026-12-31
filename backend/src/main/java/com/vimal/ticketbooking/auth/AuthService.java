package com.vimal.ticketbooking.auth;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vimal.ticketbooking.common.BadRequestException;
import com.vimal.ticketbooking.common.ConflictException;
import com.vimal.ticketbooking.user.Role;
import com.vimal.ticketbooking.user.User;
import com.vimal.ticketbooking.user.UserRepository;
import com.vimal.ticketbooking.user.UserResponse;

@Service
public class AuthService {

	// BCrypt ignores everything after the first 72 bytes, and Spring's encoder rejects longer input.
	private static final int BCRYPT_MAX_BYTES = 72;

	private static final String EMAIL_TAKEN = "An account with this email already exists.";

	private final UserRepository userRepository;

	private final PasswordEncoder passwordEncoder;

	private final TokenService tokenService;

	// Checked when the email doesn't exist, so a wrong email takes as long as a wrong password
	// and the response time doesn't reveal which emails have accounts.
	private final String dummyHash;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.tokenService = tokenService;
		this.dummyHash = passwordEncoder.encode("dummy-password-for-timing");
	}

	@Transactional
	public UserResponse register(RegisterRequest request) {
		String email = normalizeEmail(request.email());
		if (request.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
			throw new BadRequestException("Password must be at most " + BCRYPT_MAX_BYTES + " bytes.");
		}
		if (userRepository.existsByEmail(email)) {
			throw new ConflictException(EMAIL_TAKEN);
		}

		User user = new User(request.name().strip(), email, passwordEncoder.encode(request.password()), Role.USER);
		try {
			return UserResponse.from(userRepository.saveAndFlush(user));
		}
		catch (DataIntegrityViolationException ex) {
			// Two registrations with the same email at the same moment: the UNIQUE constraint
			// on users.email stops the second one.
			throw new ConflictException(EMAIL_TAKEN);
		}
	}

	// Used at startup. Returns false if an account with this email already exists; its password
	// and role are left unchanged.
	@Transactional
	public boolean createAdminIfMissing(String email, String password) {
		String normalizedEmail = normalizeEmail(email);
		if (userRepository.existsByEmail(normalizedEmail)) {
			return false;
		}
		if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
			throw new IllegalStateException("ADMIN_PASSWORD must be 8 to " + BCRYPT_MAX_BYTES + " bytes long.");
		}
		userRepository.save(new User("Admin", normalizedEmail, passwordEncoder.encode(password), Role.ADMIN));
		return true;
	}

	// A wrong email and a wrong password get the same error, so attackers can't find out
	// which emails are registered.
	@Transactional(readOnly = true)
	public LoginResponse login(LoginRequest request) {
		Optional<User> user = userRepository.findByEmail(normalizeEmail(request.email()));
		String hash = user.map(User::getPasswordHash).orElse(dummyHash);
		boolean passwordMatches = passwordEncoder.matches(request.password(), hash);

		if (user.isEmpty() || !passwordMatches) {
			throw new BadCredentialsException("Invalid email or password.");
		}
		return tokenService.issueToken(user.get());
	}

	// Emails are stored lowercased, so "Asha@Example.com" and "asha@example.com" are one account.
	private static String normalizeEmail(String email) {
		return email.strip().toLowerCase(Locale.ROOT);
	}

}
