package com.tak.web.config;

import com.tak.web.service.AdminBootstrapService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Locale;
import java.util.Set;

/**
 * Wires SuperAdmin bootstrap and enforces the production password guard.
 */
@Configuration
public class AdminBootstrapConfig {

    private static final String PLACEHOLDER_PREFIX = "__REPLACE";
    private static final int MIN_PRODUCTION_PASSWORD_LENGTH = 12;
    private static final Set<String> COMMON_PASSWORDS = Set.of(
            "passwordpassword", "administrator", "admin12345678", "welcome123456"
    );

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Bean
    public CommandLineRunner bootstrapSuperAdminRunner(PropSphereProperties properties,
                                                     AdminBootstrapService adminBootstrapService) {
        return args -> {
            PropSphereProperties.Admin admin = properties.getAdmin();
            boolean isProd = activeProfile != null && activeProfile.toLowerCase().contains("prod");
            String password = admin.getPassword();

            if (isProd) {
                String normalizedPassword = password == null ? "" : password.toLowerCase(Locale.ROOT);
                boolean containsUpper = password != null && password.chars().anyMatch(Character::isUpperCase);
                boolean containsLower = password != null && password.chars().anyMatch(Character::isLowerCase);
                boolean containsDigit = password != null && password.chars().anyMatch(Character::isDigit);
                boolean containsSymbol = password != null && password.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch));
                int characterGroups = (containsUpper ? 1 : 0) + (containsLower ? 1 : 0)
                        + (containsDigit ? 1 : 0) + (containsSymbol ? 1 : 0);
                String normalizedUsername = admin.getUsername() == null
                        ? "" : admin.getUsername().trim().toLowerCase(Locale.ROOT);
                boolean weakPassword = password == null || password.isBlank()
                        || password.length() < MIN_PRODUCTION_PASSWORD_LENGTH
                        || password.startsWith(PLACEHOLDER_PREFIX)
                        || normalizedPassword.contains("change_me")
                        || normalizedPassword.contains("password")
                        || (!normalizedUsername.isEmpty() && normalizedPassword.contains(normalizedUsername))
                        || COMMON_PASSWORDS.contains(normalizedPassword)
                        || characterGroups < 3;
                if (weakPassword) {
                    throw new IllegalStateException(
                        "STARTUP ABORTED: DEFAULT_ADMIN_PASSWORD must be at least 12 characters, include at least three character types, and not be a common value, placeholder, or the admin username when running in 'prod' profile."
                    );
                }
            } else if (password == null || password.isBlank() || password.startsWith(PLACEHOLDER_PREFIX)) {
                password = "admin";
            }

            adminBootstrapService.seedDefaultAdmin(admin, password);
        };
    }
}
