package com.tak.web.config;

import com.tak.web.model.User;
import com.tak.web.service.LoginAttemptService;
import com.tak.web.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_OWNER = "OWNER";
    public static final String ROLE_TENANT = "TENANT";

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserService userService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationSuccessHandler roleBasedSuccessHandler(UserService userService, LoginAttemptService loginAttemptService) {
        return (request, response, authentication) -> {
            String username = authentication.getName();
            loginAttemptService.loginSucceeded(username);

            User user = userService.findByUsernameOrEmail(username)
                    .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

            // Store sanitized user in session (never retain password hash)
            User sessionUser = userService.sanitizeUser(user);
            HttpSession session = request.getSession(true);
            session.setAttribute("currentUser", sessionUser);

            // Enforce mandatory password rotation on first login in production profile
            if ("prod".equalsIgnoreCase(activeProfile) && Boolean.TRUE.equals(user.getMustChangePassword())) {
                response.sendRedirect(request.getContextPath() + "/change-password");
                return;
            }

            // Redirect strictly according to database role
            if (user.isAdmin()) {
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            } else if (user.isOwner()) {
                response.sendRedirect(request.getContextPath() + "/owner/dashboard");
            } else {
                response.sendRedirect(request.getContextPath() + "/tenant/search");
            }
        };
    }

    @Bean
    public AuthenticationFailureHandler throttlingFailureHandler(LoginAttemptService loginAttemptService) {
        return (request, response, exception) -> {
            String username = request.getParameter("username");
            if (username != null && !username.isBlank()) {
                loginAttemptService.loginFailed(username.trim());
            }
            response.sendRedirect(request.getContextPath() + "/login?error=true");
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           DaoAuthenticationProvider authenticationProvider,
                                           AuthenticationSuccessHandler roleBasedSuccessHandler,
                                           AuthenticationFailureHandler throttlingFailureHandler) throws Exception {
        http
            .authenticationProvider(authenticationProvider)
            // CSRF protection enabled by default (Thymeleaf th:action automatically attaches _csrf tokens)
            .csrf(Customizer.withDefaults())
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
                .contentTypeOptions(content -> {})
            )
            .sessionManagement(session -> session
                .sessionFixation(fixation -> fixation.changeSessionId())
            )
            .authorizeHttpRequests(auth -> auth
                // 1. Public Web & Static Assets
                .requestMatchers(
                    "/",
                    "/login",
                    "/signup",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/uploads/**",
                    "/error",
                    "/favicon.ico"
                ).permitAll()

                // 2. SuperAdmin Governance Area
                .requestMatchers("/admin/**").hasRole(ROLE_ADMIN)

                // 3. Property Owner Management Area
                .requestMatchers("/owner/**").hasAnyRole(ROLE_OWNER, ROLE_ADMIN)

                // 4. Tenant Discovery & Leases Area
                .requestMatchers("/tenant/**").hasAnyRole(ROLE_TENANT, ROLE_ADMIN)

                // 5. Authenticated Operational Modules (Password Update, Digital Leases, Maintenance, Transport)
                .requestMatchers(
                    "/change-password",
                    "/lease/**",
                    "/maintenance/**",
                    "/transport/**"
                ).authenticated()

                // 6. Strict Default: any other request requires authentication
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler(roleBasedSuccessHandler)
                .failureHandler(throttlingFailureHandler)
                .permitAll()
            )
            .logout(logout -> logout
                // Strictly POST-only logout protected by CSRF token
                .logoutRequestMatcher(request ->
                    "POST".equalsIgnoreCase(request.getMethod())
                    && "/logout".equals(request.getRequestURI().substring(request.getContextPath().length())))
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}
