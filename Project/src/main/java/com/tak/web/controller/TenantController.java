package com.tak.web.controller;

import com.tak.web.model.AgencySettings;
import com.tak.web.model.Flat;
import com.tak.web.model.LeaseAgreement;
import com.tak.web.model.MaintenanceTicket;
import com.tak.web.model.User;
import com.tak.web.repository.LeaseAgreementRepository;
import com.tak.web.repository.MaintenanceTicketRepository;
import com.tak.web.service.AgencySettingsService;
import com.tak.web.service.CurrencyService;
import com.tak.web.service.FlatService;
import com.tak.web.service.LocationService;
import com.tak.web.service.UserService;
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

import java.util.List;

@Controller
@RequestMapping("/tenant")
@PreAuthorize("hasAnyRole('TENANT', 'ADMIN')")
public class TenantController {

    private final FlatService flatService;
    private final CurrencyService currencyService;
    private final MaintenanceTicketRepository ticketRepository;
    private final LeaseAgreementRepository leaseRepository;
    private final LocationService locationService;
    private final AgencySettingsService agencySettingsService;
    private final UserService userService;

    @Autowired
    public TenantController(FlatService flatService,
                            CurrencyService currencyService,
                            MaintenanceTicketRepository ticketRepository,
                            LeaseAgreementRepository leaseRepository,
                            LocationService locationService,
                            AgencySettingsService agencySettingsService,
                            UserService userService) {
        this.flatService = flatService;
        this.currencyService = currencyService;
        this.ticketRepository = ticketRepository;
        this.leaseRepository = leaseRepository;
        this.locationService = locationService;
        this.agencySettingsService = agencySettingsService;
        this.userService = userService;
    }

    private User requireTenantOrAdmin(HttpSession session, Authentication authentication) {
        User user = userService.resolveCurrentUser(session, authentication);
        if (user == null || (!user.isTenant() && !user.isAdmin())) {
            throw new AccessDeniedException("Tenant or Admin role required.");
        }
        return user;
    }

    @GetMapping("/search")
    public String showSearchPage(@RequestParam(required = false) String leaseSigned,
                                 HttpSession session,
                                 Authentication authentication,
                                 Model model) {
        User user = requireTenantOrAdmin(session, authentication);

        List<LeaseAgreement> myLeases = leaseRepository.findByTenantId(user.getUserId());
        List<MaintenanceTicket> myTickets = ticketRepository.findByTenantIdOrderByCreatedAtDesc(user.getUserId());
        AgencySettings settings = agencySettingsService.getSettings();

        model.addAttribute("user", user);
        model.addAttribute("settings", settings);
        model.addAttribute("myLeases", myLeases);
        model.addAttribute("myTickets", myTickets);
        model.addAttribute("locations", locationService.getActiveLocations());
        model.addAttribute("currencyService", currencyService);

        if (leaseSigned != null) {
            model.addAttribute("success", "Lease agreement signed and property reserved successfully!");
        }

        return "tenant-search";
    }

    @GetMapping("/results")
    public String showResults(@RequestParam(required = false) String location,
                              @RequestParam(required = false) Double maxRent,
                              @RequestParam(required = false) Integer minSize,
                              @RequestParam(required = false) String ticketCreated,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "9") int size,
                              HttpSession session,
                              Authentication authentication,
                              Model model) {
        User user = requireTenantOrAdmin(session, authentication);

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        Page<Flat> flatPage = flatService.searchFlats(location, maxRent, minSize, PageRequest.of(safePage, safeSize));
        AgencySettings settings = agencySettingsService.getSettings();

        model.addAttribute("user", user);
        model.addAttribute("settings", settings);
        model.addAttribute("flatPage", flatPage);
        model.addAttribute("flats", flatPage.getContent());
        model.addAttribute("currentPage", safePage);
        model.addAttribute("totalPages", flatPage.getTotalPages());
        model.addAttribute("totalElements", flatPage.getTotalElements());
        model.addAttribute("pageSize", safeSize);
        model.addAttribute("searchLocation", location);
        model.addAttribute("searchMaxRent", maxRent);
        model.addAttribute("searchMinSize", minSize);
        model.addAttribute("locations", locationService.getActiveLocations());
        model.addAttribute("currencyService", currencyService);

        if (ticketCreated != null) {
            model.addAttribute("success", "Maintenance request submitted to property management.");
        }

        // Required advance payment calculation
        if (maxRent != null) {
            double advance = user.calculateAdvance(maxRent);
            model.addAttribute("estimatedAdvance", advance);
            model.addAttribute("estimatedAdvanceFormatted", currencyService.format(advance, settings.getDefaultCurrency()));
        }

        return "results";
    }
}
