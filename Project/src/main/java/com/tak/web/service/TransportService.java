package com.tak.web.service;

import com.tak.web.model.AgencySettings;
import com.tak.web.model.TransportBooking;
import com.tak.web.model.User;
import com.tak.web.repository.TransportBookingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class TransportService {

    private static final Set<String> VALID_STATUSES = Set.of("PENDING", "CONFIRMED", "ASSIGNED", "COMPLETED", "CANCELLED");

    private final TransportBookingRepository bookingRepository;
    private final AgencySettingsService settingsService;

    public TransportService(TransportBookingRepository bookingRepository, AgencySettingsService settingsService) {
        this.bookingRepository = bookingRepository;
        this.settingsService = settingsService;
    }

    /**
     * Calculates moving cost based on vehicle size, helpers count, and distance
     * using the Agency's active rates and currency.
     */
    public double calculateCost(String size, int workers, Double distanceKm) {
        if (workers < 0) {
            throw new IllegalArgumentException("Worker count cannot be negative!");
        }

        AgencySettings settings = settingsService.getSettings();
        double base = settings.getBaseFareForTruck(size);
        double workerCost = workers * settings.getTransportWorkerRate();
        double distance = (distanceKm != null && distanceKm > 0) ? distanceKm : 10.0;
        double distanceCost = distance * settings.getTransportPerKmRate();

        return Math.round((base + workerCost + distanceCost) * 100.0) / 100.0;
    }

    /**
     * Creates and stores a real moving booking in the database.
     */
    public TransportBooking createBooking(Integer userId,
                                          String customerName,
                                          String customerPhone,
                                          String customerEmail,
                                          String pickupAddress,
                                          String destinationAddress,
                                          LocalDate movingDate,
                                          String movingTimeSlot,
                                          String truckSize,
                                          Integer workersCount,
                                          Double estimatedDistanceKm,
                                          String specialInstructions) {
        AgencySettings settings = settingsService.getSettings();
        double totalCost = calculateCost(truckSize, workersCount != null ? workersCount : 2, estimatedDistanceKm);

        TransportBooking booking = new TransportBooking();
        booking.setUserId(userId);
        booking.setCustomerName(customerName);
        booking.setCustomerPhone(customerPhone);
        booking.setCustomerEmail(customerEmail);
        booking.setPickupAddress(pickupAddress);
        booking.setDestinationAddress(destinationAddress);
        booking.setMovingDate(movingDate != null ? movingDate : LocalDate.now().plusDays(1));
        booking.setMovingTimeSlot(movingTimeSlot != null ? movingTimeSlot : "Morning (8 AM - 12 PM)");
        booking.setTruckSize(truckSize != null ? truckSize : "Medium");
        booking.setWorkersCount(workersCount != null ? workersCount : 2);
        booking.setEstimatedDistanceKm(estimatedDistanceKm != null ? estimatedDistanceKm : 10.0);
        booking.setCurrency(settings.getDefaultCurrency());
        booking.setTotalCost(totalCost);
        booking.setStatus("PENDING");
        booking.setSpecialInstructions(specialInstructions);
        booking.setCreatedAt(LocalDateTime.now());

        return bookingRepository.save(booking);
    }

    public List<TransportBooking> getBookingsByUser(Integer userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<TransportBooking> getAllBookings() {
        return bookingRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<TransportBooking> getBookingById(Integer id) {
        return bookingRepository.findById(id);
    }

    public TransportBooking updateBookingStatus(Integer id, String status, String assignedPartner) {
        TransportBooking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + id));
        if (status != null && !status.isBlank()) {
            String normalizedStatus = status.trim().toUpperCase();
            if (!VALID_STATUSES.contains(normalizedStatus)) {
                throw new IllegalArgumentException("Invalid booking status: " + status);
            }
            booking.setStatus(normalizedStatus);
        }
        if (assignedPartner != null) {
            booking.setAssignedPartner(assignedPartner);
        }
        return bookingRepository.save(booking);
    }

    public void cancelBooking(Integer id) {
        updateBookingStatus(id, "CANCELLED", null);
    }

    public void cancelBookingForUser(Integer id, User user) {
        if (user == null) {
            throw new AccessDeniedException("Authentication required.");
        }
        TransportBooking booking = user.isAdmin()
                ? bookingRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"))
                : bookingRepository.findByIdAndUserId(id, user.getUserId())
                        .orElseThrow(() -> bookingRepository.existsById(id)
                                ? new AccessDeniedException("Unauthorized: You do not own this moving booking.")
                                : new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);
    }
}
