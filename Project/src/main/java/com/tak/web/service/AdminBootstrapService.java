package com.tak.web.service;

import com.tak.web.config.PropSphereProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Handles administrative account seeding separately from Spring configuration wiring.
 */
@Service
public class AdminBootstrapService {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapService.class);

    private final UserService userService;

    public AdminBootstrapService(UserService userService) {
        this.userService = userService;
    }

    public void seedDefaultAdmin(PropSphereProperties.Admin adminConfig, String effectivePassword) {
        userService.initSuperAdmin(
                adminConfig.getUsername(),
                effectivePassword,
                adminConfig.getPhone(),
                adminConfig.getEmail()
        );
        log.info("SuperAdmin bootstrap verified for account: {}", adminConfig.getUsername());
    }
}
