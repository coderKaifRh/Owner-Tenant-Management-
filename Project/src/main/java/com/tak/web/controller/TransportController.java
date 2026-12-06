package com.tak.web.controller;

import com.tak.web.model.AgencySettings;
import com.tak.web.model.TransportBooking;
import com.tak.web.model.User;
import com.tak.web.service.AgencySettingsService;
import com.tak.web.service.CurrencyService;
import com.tak.web.service.LocationService;
import com.tak.web.service.TransportService;
import com.tak.web.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/transport")
@PreAuthorize("isAuthenticated()")
public class TransportController {

    private final TransportService transportService;
    private final AgencySettingsService settingsService;
    private final CurrencyService currencyService;
    private final LocationService locationService;
    private final UserService userService;

    @Autowired
    public TransportController(TransportService transportService,
                               AgencySettingsService settingsService,
                               CurrencyService currencyService,
                               LocationService locationService,
                               UserService userService) {
        this.transportService = transportService;
        this.settingsService = settingsService;
        this.currencyService = currencyService;
        this.locationService = locationService;
        this.userService = userService;
    }

    @GetMapping
    public String showTransportPage(@RequestParam(required = false) String booked,
                                    @RequestParam(required = false) Integer ref,
                                    HttpSession session,
                                    Authentication authentication,
                                    Model model) {
        User user = userService.resolveCurrentUser(session, authentication);
        if (user == null) {
            throw new AccessDeniedException("Authentication required.");
        }
        AgencySettings settings = settingsService.getSettings();

        model.addAttribute("user", user);
        model.addAttribute("settings", settings);
        model.addAttribute("currencyService", currencyService);
        model.addAttribute("activeLocations", locationService.getActiveLocations());

        List<TransportBooking> userBookings = transportService.getBookingsByUser(user.getUserId());
        model.addAttribute("myBookings", userBookings);

        if (booked != null) {
            model.addAttribute("bookingSuccess", true);
            model.addAttribute("refId", ref);
        }

        return "transport";
    }

    @PostMapping("/calculate")
    @PreAuthorize("isAuthenticated()")
    public String calculateFare(@RequestParam String size,
                                @RequestParam Integer workers,
                                @RequestParam(required = false, defaultValue = "10.0") Double distanceKm,
                                HttpSession session,
                                Authentication authentication,
                                Model model) {
        User user = userService.resolveCurrentUser(session, authentication);
        if (user == null) {
            throw new AccessDeniedException("Authentication required.");
        }
        AgencySettings settings = settingsService.getSettings();

        model.addAttribute("user", user);
        model.addAttribute("settings", settings);
        model.addAttribute("currencyService", currencyService);
        model.addAttribute("activeLocations", locationService.getActiveLocations());
        model.addAttribute("myBookings", transportService.getBookingsByUser(user.getUserId()));

        try {
            double totalCost = transportService.calculateCost(size, workers, distanceKm);
            model.addAttribute("selectedSize", size);
            model.addAttribute("workerCount", workers);
            model.addAttribute("distanceKm", distanceKm);
            model.addAttribute("totalCost", totalCost);
            model.addAttribute("formattedCost", currencyService.format(totalCost, settings.getDefaultCurrency()));
            model.addAttribute("calculated", true);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        return "transport";
    }

    @PostMapping("/book")
    @PreAuthorize("isAuthenticated()")
    public String bookTransport(@RequestParam String customerName,
                                @RequestParam String customerPhone,
                                @RequestParam(required = false) String customerEmail,
                                @RequestParam String pickupAddress,
                                @RequestParam String destinationAddress,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate movingDate,
                                @RequestParam String movingTimeSlot,
                                @RequestParam String truckSize,
                                @RequestParam(defaultValue = "2") Integer workersCount,
                                @RequestParam(required = false, defaultValue = "10.0") Double estimatedDistanceKm,
                                @RequestParam(required = false) String specialInstructions,
                                HttpSession session,
                                Authentication authentication,
                                Model model) {
        User user = userService.resolveCurrentUser(session, authentication);
        if (user == null) {
            throw new AccessDeniedException("Authentication required to book transport.");
        }

        try {
            TransportBooking booking = transportService.createBooking(
                    user.getUserId(),
                    customerName,
                    customerPhone,
                    customerEmail,
                    pickupAddress,
                    destinationAddress,
                    movingDate,
                    movingTimeSlot,
                    truckSize,
                    workersCount,
                    estimatedDistanceKm,
                    specialInstructions
            );

            return "redirect:/transport?booked=true&ref=" + booking.getId();
        } catch (Exception e) {
            AgencySettings settings = settingsService.getSettings();
            model.addAttribute("user", user);
            model.addAttribute("settings", settings);
            model.addAttribute("currencyService", currencyService);
            model.addAttribute("activeLocations", locationService.getActiveLocations());
            model.addAttribute("myBookings", transportService.getBookingsByUser(user.getUserId()));
            model.addAttribute("error", "Failed to book moving service: " + e.getMessage());
            return "transport";
        }
    }

    @PostMapping("/cancel/{id}")
    @PreAuthorize("isAuthenticated()")
    public String cancelBooking(@PathVariable("id") Integer id,
                                HttpSession session,
                                Authentication authentication) {
        User user = userService.resolveCurrentUser(session, authentication);
        transportService.cancelBookingForUser(id, user);
        return "redirect:/transport";
    }
}
