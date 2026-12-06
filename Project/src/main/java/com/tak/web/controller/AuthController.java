package com.tak.web.controller;

import com.tak.web.model.User;
import com.tak.web.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Handles public entry views, customer self-registration, and password updates.
 * Authentication (POST /login) and Logout (POST /logout) are handled natively
 * by the Spring Security filter chain with CSRF protection and DaoAuthenticationProvider.
 */
@Controller
public class AuthController {

    private final UserService userService;
    private final MessageSource messageSource;

    @Autowired
    public AuthController(UserService userService, MessageSource messageSource) {
        this.userService = userService;
        this.messageSource = messageSource;
    }

    private String msg(String code) {
        return messageSource.getMessage(code, null, LocaleContextHolder.getLocale());
    }

    /**
     * Serves the login portal directly at root with HTTP 200 OK.
     */
    @GetMapping("/")
    public String home(Model model) {
        return showLoginPage(null, null, null, model);
    }

    @GetMapping("/login")
    public String showLoginPage(@RequestParam(required = false) String registered,
                                @RequestParam(required = false) String logout,
                                @RequestParam(required = false) String error,
                                Model model) {
        if (registered != null) {
            model.addAttribute("success", msg("auth.registered.success"));
        }
        if (logout != null) {
            model.addAttribute("info", msg("auth.logout.success"));
        }
        if (error != null) {
            model.addAttribute("error", msg("auth.login.error"));
        }
        return "login";
    }

    @GetMapping("/signup")
    public String showSignupPage() {
        return "signup";
    }

    @PostMapping("/signup")
    public String handleSignup(@RequestParam String username,
                               @RequestParam String password,
                               @RequestParam String role,
                               @RequestParam String phone,
                               Model model) {
        try {
            // Strict server-side whitelist in UserService.register: allows only 'Owner' or 'Tenant'
            userService.register(username, password, role, phone);
            return "redirect:/login?registered=true";
        } catch (IllegalArgumentException e) {
            return renderAuthViewError("signup", null, e.getMessage(), model);
        }
    }

    @GetMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public String showChangePasswordPage(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        return "change-password";
    }

    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public String handleChangePassword(@RequestParam String currentPassword,
                                       @RequestParam String newPassword,
                                       @RequestParam String confirmPassword,
                                       Authentication authentication,
                                       HttpSession session,
                                       Model model) {
        try {
            if (!newPassword.equals(confirmPassword)) {
                throw new IllegalArgumentException(msg("auth.password.mismatch"));
            }
            User updated = userService.changePassword(authentication.getName(), currentPassword, newPassword);
            session.setAttribute("currentUser", updated);
            if (updated.isAdmin()) {
                return "redirect:/admin/dashboard?passwordChanged=true";
            } else if (updated.isOwner()) {
                return "redirect:/owner/dashboard?passwordChanged=true";
            } else {
                return "redirect:/tenant/search?passwordChanged=true";
            }
        } catch (IllegalArgumentException e) {
            return renderAuthViewError("change-password", authentication.getName(), e.getMessage(), model);
        }
    }

    private String renderAuthViewError(String viewName, String username, String message, Model model) {
        if (username != null) {
            model.addAttribute("username", username);
        }
        model.addAttribute("error", message);
        return viewName;
    }
}
