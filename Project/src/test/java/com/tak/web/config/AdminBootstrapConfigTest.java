package com.tak.web.config;

import com.tak.web.service.AdminBootstrapService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminBootstrapConfigTest {

    private AdminBootstrapConfig config;
    private AdminBootstrapService bootstrapService;
    private PropSphereProperties properties;

    @BeforeEach
    void setUp() {
        config = new AdminBootstrapConfig();
        bootstrapService = mock(AdminBootstrapService.class);
        properties = new PropSphereProperties();
        properties.getAdmin().setUsername("admin");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"admin", "ADMIN", "__REPLACE_WITH_STRONG_ADMIN_PASSWORD__", "change_me_strong", "short7"})
    void prodProfile_abortsStartupWhenAdminPasswordWeakOrPlaceholder(String weakPassword) {
        ReflectionTestUtils.setField(config, "activeProfile", "prod");
        properties.getAdmin().setPassword(weakPassword);

        CommandLineRunner runner = config.bootstrapSuperAdminRunner(properties, bootstrapService);
        assertThrows(IllegalStateException.class, () -> runner.run());
        verify(bootstrapService, never()).seedDefaultAdmin(any(), any());
    }

    @Test
    void prodProfile_succeedsWithStrongPassword() throws Exception {
        ReflectionTestUtils.setField(config, "activeProfile", "prod");
        properties.getAdmin().setPassword("S3cur3Pr0dP@ssw0rd!");

        CommandLineRunner runner = config.bootstrapSuperAdminRunner(properties, bootstrapService);
        runner.run();

        verify(bootstrapService, times(1)).seedDefaultAdmin(properties.getAdmin(), "S3cur3Pr0dP@ssw0rd!");
    }

    @Test
    void devProfile_allowsPlaceholderFallbackWithoutFailure() throws Exception {
        ReflectionTestUtils.setField(config, "activeProfile", "dev");
        properties.getAdmin().setPassword("__REPLACE_WITH_STRONG_ADMIN_PASSWORD__");

        CommandLineRunner runner = config.bootstrapSuperAdminRunner(properties, bootstrapService);
        runner.run();

        verify(bootstrapService, times(1)).seedDefaultAdmin(properties.getAdmin(), "admin");
    }
}
