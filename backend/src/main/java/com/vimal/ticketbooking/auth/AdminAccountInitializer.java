package com.vimal.ticketbooking.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

// Creates the admin account from ADMIN_EMAIL and ADMIN_PASSWORD when the app starts.
// Register only ever creates USER accounts, so this is the only way to get an admin.
@Component
public class AdminAccountInitializer implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminAccountInitializer.class);

	private final AuthService authService;

	private final String email;

	private final String password;

	public AdminAccountInitializer(AuthService authService, @Value("${app.admin.email:}") String email,
			@Value("${app.admin.password:}") String password) {
		this.authService = authService;
		this.email = email;
		this.password = password;
	}

	@Override
	public void run(ApplicationArguments args) {
		boolean hasEmail = StringUtils.hasText(email);
		boolean hasPassword = StringUtils.hasText(password);

		if (!hasEmail && !hasPassword) {
			log.info("ADMIN_EMAIL and ADMIN_PASSWORD are not set; skipping admin account creation.");
			return;
		}
		if (hasEmail != hasPassword) {
			throw new IllegalStateException("Set both ADMIN_EMAIL and ADMIN_PASSWORD, or neither.");
		}

		// Never log the password.
		if (authService.createAdminIfMissing(email, password)) {
			log.info("Created admin account {}.", email.strip());
		}
		else {
			log.info("Account {} already exists; leaving it unchanged.", email.strip());
		}
	}

}
