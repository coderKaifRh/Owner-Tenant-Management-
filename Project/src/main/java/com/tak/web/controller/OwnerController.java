package com.tak.web.controller;

import com.tak.web.model.AgencySettings;
import com.tak.web.model.Flat;
import com.tak.web.model.MaintenanceTicket;
import com.tak.web.model.User;
import com.tak.web.repository.MaintenanceTicketRepository;
import com.tak.web.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/owner")
@PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
public class OwnerController {

    private final FlatService flatService;
    private final CurrencyService currencyService;
    private final MaintenanceTicketRepository ticketRepository;
    private final LocationService locationService;
    private final AgencySettingsService agencySettingsService;
    private final UserService userService;

    @Autowired
    public OwnerController(FlatService flatService,
                           CurrencyService currencyService,
                           MaintenanceTicketRepository ticketRepository,
                           LocationService locationService,
                           AgencySettingsService agencySettingsService,
                           UserService userService) {
        this.flatService = flatService;
        this.currencyService = currencyService;
        this.ticketRepository = ticketRepository;
        this.locationService = locationService;
        this.agencySettingsService = agencySettingsService;
        this.userService = userService;
    }

    private User requireOwnerOrAdmin(HttpSession session, Authentication authentication) {
        User user = userService.resolveCurrentUser(session, authentication);
        if (user == null || (!user.isOwner() && !user.isAdmin())) {
            throw new AccessDeniedException("Owner or Admin role required.");
        }
        return user;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String success,
                            @RequestParam(required = false) String deleted,
                            @RequestParam(required = false) String error,
                            @RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "10") int size,
                            HttpSession session,
                            Authentication authentication,
                            Model model) {
        User user = requireOwnerOrAdmin(session, authentication);

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        Page<Flat> flatPage = flatService.getFlatsByOwner(user.getUserId(), PageRequest.of(safePage, safeSize));
        List<MaintenanceTicket> tickets = ticketRepository.findByOwnerIdOrderByCreatedAtDesc(user.getUserId());
        AgencySettings settings = agencySettingsService.getSettings();

        model.addAttribute("user", user);
        model.addAttribute("flatPage", flatPage);
        model.addAttribute("flats", flatPage.getContent());
        model.addAttribute("currentPage", safePage);
        model.addAttribute("totalPages", flatPage.getTotalPages());
        model.addAttribute("totalElements", flatPage.getTotalElements());
        model.addAttribute("tickets", tickets);
        model.addAttribute("settings", settings);
        model.addAttribute("locations", locationService.getActiveLocations());
        model.addAttribute("currencies", currencyService.getSupportedCurrencies());
        model.addAttribute("currencyService", currencyService);

        if (success != null) {
            model.addAttribute("success", "Property listing submitted successfully! Pending agency moderation review.");
        }
        if (deleted != null) {
            model.addAttribute("info", "Property listing and media files deleted successfully.");
        }
        if (error != null) {
            model.addAttribute("error", error);
        }

        return "owner-dashboard";
    }

    @PostMapping("/add-flat")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public String addFlat(@RequestParam(required = false) String title,
                          @RequestParam String location,
                          @RequestParam Double rent,
                          @RequestParam Integer size,
                          @RequestParam Integer bedroom,
                          @RequestParam Integer washroom,
                          @RequestParam(required = false, defaultValue = "USD") String currency,
                          @RequestParam(required = false, defaultValue = "sqft") String areaUnit,
                          @RequestParam(required = false) String description,
                          @RequestParam(value = "photos", required = false) MultipartFile[] photos,
                          HttpSession session,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        User user = requireOwnerOrAdmin(session, authentication);
        try {
            flatService.createListingForOwner(title, location, rent, size, bedroom, washroom, currency, areaUnit, description, photos, user);
            return "redirect:/owner/dashboard?success=true";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addAttribute("error", e.getMessage());
            return "redirect:/owner/dashboard";
        } catch (IOException e) {
            redirectAttributes.addAttribute("error", "Failed to upload image. Please try again.");
            return "redirect:/owner/dashboard";
        }
    }

    @PostMapping("/flat/{id}/toggle-status")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public String toggleStatus(@PathVariable("id") Integer flatId, HttpSession session, Authentication authentication) {
        User user = requireOwnerOrAdmin(session, authentication);
        flatService.toggleStatusForUser(flatId, user);
        return "redirect:/owner/dashboard";
    }

    @PostMapping("/flat/{id}/delete")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public String deleteFlat(@PathVariable("id") Integer flatId, HttpSession session, Authentication authentication) {
        User user = requireOwnerOrAdmin(session, authentication);
        flatService.deleteFlat(flatId, user.getUserId(), user.isAdmin());
        return "redirect:/owner/dashboard?deleted=true";
    }
}
