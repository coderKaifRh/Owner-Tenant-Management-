package com.tak.web.controller;

import com.tak.web.model.User;
import com.tak.web.service.AgencySettingsService;
import com.tak.web.service.CurrencyService;
import com.tak.web.service.LeaseService;
import com.tak.web.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/lease")
@PreAuthorize("isAuthenticated()")
public class LeaseController {

    private final LeaseService leaseService;
    private final AgencySettingsService agencySettingsService;
    private final CurrencyService currencyService;
    private final UserService userService;

    @Autowired
    public LeaseController(LeaseService leaseService,
                           AgencySettingsService agencySettingsService,
                           CurrencyService currencyService,
                           UserService userService) {
        this.leaseService = leaseService;
        this.agencySettingsService = agencySettingsService;
        this.currencyService = currencyService;
        this.userService = userService;
    }

    private User requireAuthenticatedUser(HttpSession session, Authentication authentication) {
        User user = userService.resolveCurrentUser(session, authentication);
        if (user == null) {
            throw new AccessDeniedException("Authentication required.");
        }
        return user;
    }

    private String renderLeaseView(User user, LeaseService.LeaseViewModel view, Model model) {
        model.addAttribute("user", user);
        model.addAttribute("flat", view.flat());
        model.addAttribute("deposit", view.deposit());
        model.addAttribute("startDate", view.startDate());
        model.addAttribute("endDate", view.endDate());
        model.addAttribute("settings", agencySettingsService.getSettings());
        model.addAttribute("currencyService", currencyService);
        return "lease-agreement";
    }

    @GetMapping("/view/{flatId}")
    @PreAuthorize("hasAnyRole('TENANT', 'ADMIN')")
    public String viewLease(@PathVariable("flatId") Integer flatId,
                            HttpSession session,
                            Authentication authentication,
                            Model model) {
        User user = requireAuthenticatedUser(session, authentication);
        return renderLeaseView(user, leaseService.prepareLeasePreview(flatId, user), model);
    }

    @GetMapping("/{leaseId}")
    @PreAuthorize("isAuthenticated()")
    public String viewSignedLeaseById(@PathVariable("leaseId") Integer leaseId,
                                      HttpSession session,
                                      Authentication authentication,
                                      Model model) {
        User user = requireAuthenticatedUser(session, authentication);
        return renderLeaseView(user, leaseService.getLeaseForParticipant(leaseId, user), model);
    }

    @PostMapping("/sign/{flatId}")
    @PreAuthorize("hasAnyRole('TENANT', 'ADMIN')")
    public String signLease(@PathVariable("flatId") Integer flatId,
                            HttpSession session,
                            Authentication authentication) {
        User user = requireAuthenticatedUser(session, authentication);
        leaseService.signLease(flatId, user);
        return "redirect:/tenant/search?leaseSigned=true";
    }
}
