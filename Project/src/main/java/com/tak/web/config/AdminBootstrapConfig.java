package com.tak.web.config;

import com.tak.web.service.AdminBootstrapService;
import com.tak.web.service.PasswordPolicy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires SuperAdmin bootstrap and enforces the production password guard via PasswordPolicy.
 */
@Configuration
public class AdminBootstrapConfig {

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    public CommandLineRunner bootstrapSuperAdminRunner(PropSphereProperties properties,
                                                     AdminBootstrapService adminBootstrapService) {
        return bootstrapSuperAdminRunner(properties, adminBootstrapService, new PasswordPolicy());
    }

    @Bean
    @Autowired
    public CommandLineRunner bootstrapSuperAdminRunner(PropSphereProperties properties,
                                                     AdminBootstrapService adminBootstrapService,
                                                     PasswordPolicy passwordPolicy) {
        return args -> {
            PropSphereProperties.Admin admin = properties.getAdmin();
            boolean isProd = activeProfile != null && activeProfile.toLowerCase().contains("prod");
            String password = admin.getPassword();

            if (isProd) {
                passwordPolicy.validateProdAdminPassword(password, admin.getUsername());
            } else if (passwordPolicy.isPlaceholder(password)) {
                password = "admin";
            }

            adminBootstrapService.seedDefaultAdmin(admin, password);
        };
    }
}
