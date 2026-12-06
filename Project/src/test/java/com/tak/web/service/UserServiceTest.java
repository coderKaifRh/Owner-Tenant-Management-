package com.tak.web.service;

import com.tak.web.model.User;
import com.tak.web.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepository userRepository;
    private PhoneValidatorService phoneValidatorService;
    private PasswordEncoder passwordEncoder;
    private LoginAttemptService loginAttemptService;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        phoneValidatorService = new PhoneValidatorService();
        passwordEncoder = new BCryptPasswordEncoder();
        loginAttemptService = new LoginAttemptService();
        userService = new UserService(userRepository, phoneValidatorService, passwordEncoder, loginAttemptService);

        when(userRepository.findByUsername(any())).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"Admin", "ADMIN", "admin", "SuperAdmin", "ROLE_ADMIN", "Moderator", "Owner ", "Tenant1"})
    void register_rejectsNonWhitelistedRoles(String invalidRole) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.register("testuser", "Secret123!", invalidRole, "+12025550199")
        );
        assertTrue(ex.getMessage().contains("Only 'Owner' or 'Tenant'"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_allowsOwnerAndTenantCaseInsensitively() {
        User owner = userService.register("owner1", "Secret123!", "oWnEr", "+12025550143");
        assertEquals("Owner", owner.getRole());
        assertTrue(passwordEncoder.matches("Secret123!", owner.getPassword()));

        User tenant = userService.register("tenant1", "Secret123!", "TENANT", "+12025550187");
        assertEquals("Tenant", tenant.getRole());
    }

    @Test
    void loginAttemptService_throttlesAfterMaxFailures() {
        String key = "bruteforce_target";
        assertFalse(loginAttemptService.isBlocked(key));

        for (int i = 0; i < LoginAttemptService.MAX_ATTEMPTS; i++) {
            loginAttemptService.loginFailed(key);
        }
        assertTrue(loginAttemptService.isBlocked(key));

        loginAttemptService.loginSucceeded(key);
        assertFalse(loginAttemptService.isBlocked(key));
    }
}
