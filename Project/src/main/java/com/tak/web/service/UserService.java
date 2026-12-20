package com.tak.web.service;

import com.tak.web.model.User;
import com.tak.web.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PhoneValidatorService phoneValidatorService;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptService loginAttemptService;
    private final PasswordPolicy passwordPolicy;

    public UserService(UserRepository userRepository,
                       PhoneValidatorService phoneValidatorService,
                       PasswordEncoder passwordEncoder,
                       LoginAttemptService loginAttemptService) {
        this(userRepository, phoneValidatorService, passwordEncoder, loginAttemptService, new PasswordPolicy());
    }

    @Autowired
    public UserService(UserRepository userRepository,
                       PhoneValidatorService phoneValidatorService,
                       @Lazy PasswordEncoder passwordEncoder,
                       LoginAttemptService loginAttemptService,
                       PasswordPolicy passwordPolicy) {
        this.userRepository = userRepository;
        this.phoneValidatorService = phoneValidatorService;
        this.passwordEncoder = passwordEncoder;
        this.loginAttemptService = loginAttemptService;
        this.passwordPolicy = passwordPolicy;
    }

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        String input = usernameOrEmail != null ? usernameOrEmail.trim() : "";
        if (loginAttemptService.isBlocked(input)) {
            throw new LockedException("Account temporarily locked due to too many failed login attempts. Try again later.");
        }

        User user = findByUsernameOrEmail(input)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + input));

        String roleName = "ROLE_" + user.getRole().toUpperCase();
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority(roleName))
        );
    }

    public Optional<User> findByUsernameOrEmail(String usernameOrEmail) {
        if (usernameOrEmail == null || usernameOrEmail.isBlank()) {
            return Optional.empty();
        }
        String input = usernameOrEmail.trim();
        Optional<User> userOpt = userRepository.findByUsername(input);
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByEmail(input);
        }
        return userOpt;
    }

    /**
     * Returns a sanitized User view without the BCrypt password hash for safe session storage.
     */
    public User sanitizeUser(User user) {
        if (user == null) {
            return null;
        }
        User sanitized = new User();
        sanitized.setUserId(user.getUserId());
        sanitized.setUsername(user.getUsername());
        sanitized.setRole(user.getRole());
        sanitized.setFullName(user.getFullName());
        sanitized.setEmail(user.getEmail());
        sanitized.setPhone(user.getPhone());
        sanitized.setMustChangePassword(user.getMustChangePassword());
        return sanitized;
    }

    /**
     * Resolves the authenticated User from session or Spring Security Authentication principal.
     */
    public User resolveCurrentUser(HttpSession session, Authentication authentication) {
        if (session != null) {
            Object attr = session.getAttribute("currentUser");
            if (attr instanceof User u && u.getUserId() != null) {
                return u;
            }
        }
        if (authentication != null && authentication.isAuthenticated()) {
            Optional<User> dbUser = findByUsernameOrEmail(authentication.getName());
            if (dbUser.isPresent()) {
                User sanitized = sanitizeUser(dbUser.get());
                if (session != null) {
                    session.setAttribute("currentUser", sanitized);
                }
                return sanitized;
            }
        }
        return null;
    }

    public User register(String username, String rawPassword, String role, String phone) {
        // Strict server-side role whitelist: prevent privilege escalation (cannot self-register as Admin)
        String validatedRole;
        if ("Owner".equalsIgnoreCase(role)) {
            validatedRole = "Owner";
        } else if ("Tenant".equalsIgnoreCase(role)) {
            validatedRole = "Tenant";
        } else {
            throw new IllegalArgumentException("Registration rejected: Only 'Owner' or 'Tenant' roles can be registered.");
        }

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        passwordPolicy.validateRegistrationPassword(rawPassword);
        if (!phoneValidatorService.isValid(phone)) {
            throw new IllegalArgumentException("Invalid international phone number! Please include country code (e.g. +1, +44, +880, +971).");
        }
        if (userRepository.findByUsername(username.trim()).isPresent()) {
            throw new IllegalArgumentException("Username already exists!");
        }

        String formattedPhone = phoneValidatorService.formatE164(phone);
        String encodedPassword = passwordEncoder.encode(rawPassword);

        User user = new User(username.trim(), encodedPassword, validatedRole, formattedPhone);
        return userRepository.save(user);
    }

    public User changePassword(String username, String currentPassword, String newPassword) {
        passwordPolicy.validateRotationPassword(newPassword);
        User user = findByUsernameOrEmail(username)
                .orElseThrow(() -> new IllegalArgumentException("User account not found."));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("New password must differ from the current password.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setMustChangePassword(false);
        return sanitizeUser(userRepository.save(user));
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findById(Integer id) {
        return userRepository.findById(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getUsersByRole(String role) {
        return userRepository.findByRole(role);
    }

    public Long countUsersByRole(String role) {
        return userRepository.countByRole(role);
    }

    public void deleteUser(Integer userId) {
        userRepository.deleteById(userId);
    }

    /**
     * Initializes the SuperAdmin account if not already present.
     */
    public void initSuperAdmin(String username, String rawPassword, String phone, String email) {
        Optional<User> existing = userRepository.findByUsername(username);
        if (existing.isPresent()) {
            // Preserve existing admin password if already rotated by administrator
            User admin = existing.get();
            if (!Boolean.TRUE.equals(admin.getMustChangePassword())) {
                return;
            }
        }
        User admin = existing.orElseGet(User::new);
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(rawPassword));
        admin.setRole("Admin");
        admin.setPhone(phone);
        admin.setFullName("Super Administrator");
        admin.setEmail(email != null && !email.isBlank() ? email : "admin@propsphere.com");
        admin.setMustChangePassword(true);
        userRepository.save(admin);
    }
}
