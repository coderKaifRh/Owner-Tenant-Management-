package com.tak.web.controller;

import com.tak.web.model.User;
import com.tak.web.service.MaintenanceService;
import com.tak.web.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/maintenance")
@PreAuthorize("isAuthenticated()")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;
    private final UserService userService;

    @Autowired
    public MaintenanceController(MaintenanceService maintenanceService, UserService userService) {
        this.maintenanceService = maintenanceService;
        this.userService = userService;
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('TENANT', 'ADMIN')")
    public String createTicket(@RequestParam Integer flatId,
                               @RequestParam String title,
                               @RequestParam String description,
                               @RequestParam(defaultValue = "MEDIUM") String priority,
                               HttpSession session,
                               Authentication authentication) {
        User user = userService.resolveCurrentUser(session, authentication);
        maintenanceService.createTicket(flatId, title, description, priority, user);
        return "redirect:/tenant/search?ticketCreated=true";
    }

    @PostMapping("/ticket/{id}/status")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public String updateStatus(@PathVariable("id") Integer ticketId,
                               @RequestParam String status,
                               HttpSession session,
                               Authentication authentication) {
        User user = userService.resolveCurrentUser(session, authentication);
        maintenanceService.updateTicketStatus(ticketId, status, user);
        if (user != null && user.isAdmin()) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/owner/dashboard";
    }
}
