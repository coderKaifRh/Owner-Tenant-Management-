package com.tak.web.service;

import com.tak.web.model.AgencySettings;
import com.tak.web.model.TransportBooking;
import com.tak.web.model.User;
import com.tak.web.repository.AgencySettingsRepository;
import com.tak.web.repository.TransportBookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TransportServiceTest {

    private TransportBookingRepository bookingRepository;
    private AgencySettingsRepository settingsRepository;
    private AgencySettingsService settingsService;
    private TransportService transportService;

    @BeforeEach
    void setUp() {
        bookingRepository = mock(TransportBookingRepository.class);
        settingsRepository = mock(AgencySettingsRepository.class);
        settingsService = new AgencySettingsService(settingsRepository);
        transportService = new TransportService(bookingRepository, settingsService);

        AgencySettings settings = new AgencySettings();
        settings.setTransportBaseSmall(50.0);
        settings.setTransportBaseMedium(100.0);
        settings.setTransportBaseLarge(180.0);
        settings.setTransportWorkerRate(25.0);
        settings.setTransportPerKmRate(2.0);
        settings.setDefaultCurrency("USD");
        when(settingsRepository.findAll()).thenReturn(java.util.List.of(settings));
    }

    @Test
    void calculateCost_computesFareCorrectlyAndRejectsNegativeWorkers() {
        // Medium (100) + 2 workers * 25 (50) + 10km * 2 (20) = 170.0
        assertEquals(170.0, transportService.calculateCost("Medium", 2, 10.0));
        assertThrows(IllegalArgumentException.class, () -> transportService.calculateCost("Small", -1, 10.0));
    }

    @Test
    void cancelBookingForUser_rejectsUnauthorizedUser() {
        User other = new User("other", "hash", "Tenant");
        other.setUserId(88);

        when(bookingRepository.findByIdAndUserId(44, 88)).thenReturn(Optional.empty());
        when(bookingRepository.existsById(44)).thenReturn(true);

        assertThrows(AccessDeniedException.class, () -> transportService.cancelBookingForUser(44, other));
        verify(bookingRepository, never()).save(any());
        verify(bookingRepository, never()).findById(any());
    }

    @Test
    void cancelBookingForUser_allowsOwner() {
        TransportBooking booking = new TransportBooking();
        booking.setId(44);
        booking.setUserId(5);

        User ownerUser = new User("tenant1", "hash", "Tenant");
        ownerUser.setUserId(5);

        when(bookingRepository.findByIdAndUserId(44, 5)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(TransportBooking.class))).thenAnswer(inv -> inv.getArgument(0));

        transportService.cancelBookingForUser(44, ownerUser);
        assertEquals("CANCELLED", booking.getStatus());
    }
}
