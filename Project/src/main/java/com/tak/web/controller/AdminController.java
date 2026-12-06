package com.tak.web.controller;

import com.tak.web.model.*;
import com.tak.web.repository.MaintenanceTicketRepository;
import com.tak.web.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final FlatService flatService;
    private final AgencySettingsService agencySettingsService;
    private final CurrencyService currencyService;
    private final MaintenanceTicketRepository ticketRepository;
    private final LocationService locationService;
    private final TransportService transportService;

    @Autowired
    public AdminController(UserService userService,
                           FlatService flatService,
                           AgencySettingsService agencySettingsService,
                           CurrencyService currencyService,
                           MaintenanceTicketRepository ticketRepository,
                           LocationService locationService,
                           TransportService transportService) {
        this.userService = userService;
        this.flatService = flatService;
        this.agencySettingsService = agencySettingsService;
        this.currencyService = currencyService;
        this.ticketRepository = ticketRepository;
        this.locationService = locationService;
        this.transportService = transportService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "10") int size,
                            HttpSession session,
                            Authentication authentication,
                            Model model) {
        User user = userService.resolveCurrentUser(session, authentication);
        if (user == null || !user.isAdmin()) {
            throw new AccessDeniedException("SuperAdmin role required.");
        }

        AgencySettings settings = agencySettingsService.getSettings();

        // Metrics & Statistics
        long totalUsers = userService.getAllUsers().size();
        long totalOwners = userService.countUsersByRole("Owner");
        long totalTenants = userService.countUsersByRole("Tenant");

        List<Flat> allFlats = flatService.getAllFlatsWithDetails();
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        Page<Flat> flatPage = flatService.getAllFlats(PageRequest.of(safePage, safeSize));
        long totalFlats = allFlats.size();
        long approvedFlats = allFlats.stream().filter(Flat::isApproved).count();
        long pendingFlats = allFlats.stream().filter(f -> "PENDING_APPROVAL".equalsIgnoreCase(f.getApprovalStatus())).count();

        // Total Potential Commission Calculation
        double totalVolume = allFlats.stream()
                .filter(Flat::isApproved)
                .mapToDouble(f -> f.getRent() != null ? f.getRent() : 0.0)
                .sum();
        double totalCommissionRevenue = totalVolume * (settings.getCommissionPercentage() / 100.0);

        List<MaintenanceTicket> openTickets = ticketRepository.findByStatusOrderByCreatedAtDesc("OPEN");
        List<SupportedLocation> locations = locationService.getAllLocations();
        List<TransportBooking> transportBookings = transportService.getAllBookings();

        double totalTransportRevenue = transportBookings.stream()
                .filter(b -> !"CANCELLED".equalsIgnoreCase(b.getStatus()))
                .mapToDouble(b -> b.getTotalCost() != null ? b.getTotalCost() : 0.0)
                .sum();

        List<String> supportedCountries = Arrays.asList(
                "United States", "United Kingdom", "United Arab Emirates",
                "Canada", "Australia", "Germany", "Saudi Arabia",
                "Singapore", "India", "Bangladesh"
        );

        model.addAttribute("user", user);
        model.addAttribute("settings", settings);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalOwners", totalOwners);
        model.addAttribute("totalTenants", totalTenants);
        model.addAttribute("totalFlats", totalFlats);
        model.addAttribute("approvedFlats", approvedFlats);
        model.addAttribute("pendingFlats", pendingFlats);
        model.addAttribute("totalVolumeFormatted", currencyService.format(totalVolume, settings.getDefaultCurrency()));
        model.addAttribute("commissionFormatted", currencyService.format(totalCommissionRevenue, settings.getDefaultCurrency()));
        model.addAttribute("transportRevenueFormatted", currencyService.format(totalTransportRevenue, settings.getDefaultCurrency()));

        model.addAttribute("allFlats", allFlats);
        model.addAttribute("flatPage", flatPage);
        model.addAttribute("pagedFlats", flatPage.getContent());
        model.addAttribute("currentPage", safePage);
        model.addAttribute("totalPages", flatPage.getTotalPages());
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("openTickets", openTickets);
        model.addAttribute("locations", locations);
        model.addAttribute("transportBookings", transportBookings);
        model.addAttribute("supportedCountries", supportedCountries);
        model.addAttribute("currencies", currencyService.getSupportedCurrencies());
        model.addAttribute("currencyService", currencyService);

        return "admin-dashboard";
    }

    private User requireAdmin(HttpSession session, Authentication authentication) {
        User user = userService.resolveCurrentUser(session, authentication);
        if (user == null || !user.isAdmin()) {
            throw new AccessDeniedException("SuperAdmin role required.");
        }
        return user;
    }

    @PostMapping("/flat/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public String approveFlat(@PathVariable("id") Integer flatId, HttpSession session, Authentication authentication) {
        requireAdmin(session, authentication);
        flatService.approveFlat(flatId);
        return "redirect:/admin/dashboard?approved=true";
    }

    @PostMapping("/flat/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public String rejectFlat(@PathVariable("id") Integer flatId,
                             @RequestParam(required = false, defaultValue = "Does not meet platform quality standards") String reason,
                             HttpSession session,
                             Authentication authentication) {
        requireAdmin(session, authentication);
        flatService.rejectFlat(flatId, reason);
        return "redirect:/admin/dashboard?rejected=true";
    }

    @PostMapping("/flat/{id}/toggle-featured")
    @PreAuthorize("hasRole('ADMIN')")
    public String toggleFeatured(@PathVariable("id") Integer flatId, HttpSession session, Authentication authentication) {
        requireAdmin(session, authentication);
        flatService.toggleFeatured(flatId);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/settings")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateSettings(@RequestParam String agencyName,
                                 @RequestParam(required = false) String country,
                                 @RequestParam Double commissionPercentage,
                                 @RequestParam String defaultCurrency,
                                 @RequestParam String currencySymbol,
                                 @RequestParam(required = false, defaultValue = "sqft") String areaUnit,
                                 @RequestParam String supportEmail,
                                 HttpSession session,
                                 Authentication authentication) {
        requireAdmin(session, authentication);
        agencySettingsService.updateSettings(agencyName, country, commissionPercentage, defaultCurrency, currencySymbol, areaUnit, supportEmail);
        return "redirect:/admin/dashboard?settingsSaved=true";
    }

    @PostMapping("/country-preset")
    @PreAuthorize("hasRole('ADMIN')")
    public String applyCountryPreset(@RequestParam String country, HttpSession session, Authentication authentication) {
        requireAdmin(session, authentication);
        locationService.initializeCountryPreset(country);
        return "redirect:/admin/dashboard?countryPreset=true";
    }

    @PostMapping("/location/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addLocation(@RequestParam String cityName,
                              @RequestParam(required = false) String stateOrRegion,
                              @RequestParam(required = false) String country,
                              HttpSession session,
                              Authentication authentication) {
        requireAdmin(session, authentication);
        locationService.addLocation(cityName, stateOrRegion, country);
        return "redirect:/admin/dashboard?locationAdded=true";
    }

    @PostMapping("/location/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public String toggleLocation(@PathVariable("id") Integer id, HttpSession session, Authentication authentication) {
        requireAdmin(session, authentication);
        locationService.toggleLocationActive(id);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/location/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteLocation(@PathVariable("id") Integer id, HttpSession session, Authentication authentication) {
        requireAdmin(session, authentication);
        locationService.deleteLocation(id);
        return "redirect:/admin/dashboard?locationDeleted=true";
    }

    @PostMapping("/transport/rates")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateTransportRates(@RequestParam Double baseSmall,
                                       @RequestParam Double baseMedium,
                                       @RequestParam Double baseLarge,
                                       @RequestParam Double workerRate,
                                       @RequestParam Double perKmRate,
                                       @RequestParam Double commission,
                                       HttpSession session,
                                       Authentication authentication) {
        requireAdmin(session, authentication);
        agencySettingsService.updateTransportRates(baseSmall, baseMedium, baseLarge, workerRate, perKmRate, commission);
        return "redirect:/admin/dashboard?transportRatesSaved=true";
    }

    @PostMapping("/transport/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateTransportStatus(@PathVariable("id") Integer id,
                                        @RequestParam String status,
                                        @RequestParam(required = false) String assignedPartner,
                                        HttpSession session,
                                        Authentication authentication) {
        requireAdmin(session, authentication);
        transportService.updateBookingStatus(id, status, assignedPartner);
        return "redirect:/admin/dashboard?transportUpdated=true";
    }

    @PostMapping("/flat/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteFlat(@PathVariable("id") Integer flatId, HttpSession session, Authentication authentication) {
        User admin = requireAdmin(session, authentication);
        if (!flatService.deleteFlat(flatId, admin.getUserId(), true)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found");
        }
        return "redirect:/admin/dashboard?flatDeleted=true";
    }

    @PostMapping("/user/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteUser(@PathVariable("id") Integer userId, HttpSession session, Authentication authentication) {
        User admin = requireAdmin(session, authentication);
        if (admin.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Administrators cannot delete their own active account.");
        }
        userService.deleteUser(userId);
        return "redirect:/admin/dashboard?userDeleted=true";
    }
}
