package com.tak.web.service;

import com.tak.web.model.Flat;
import com.tak.web.model.MaintenanceTicket;
import com.tak.web.model.User;
import com.tak.web.repository.FlatRepository;
import com.tak.web.repository.LeaseAgreementRepository;
import com.tak.web.repository.MaintenanceTicketRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
public class MaintenanceService {

    private static final Set<String> VALID_PRIORITIES = Set.of("LOW", "MEDIUM", "HIGH", "EMERGENCY");
    private static final Set<String> VALID_STATUSES = Set.of("OPEN", "IN_PROGRESS", "RESOLVED");

    private final MaintenanceTicketRepository ticketRepository;
    private final FlatRepository flatRepository;
    private final LeaseAgreementRepository leaseRepository;

    public MaintenanceService(MaintenanceTicketRepository ticketRepository,
                              FlatRepository flatRepository,
                              LeaseAgreementRepository leaseRepository) {
        this.ticketRepository = ticketRepository;
        this.flatRepository = flatRepository;
        this.leaseRepository = leaseRepository;
    }

    public MaintenanceTicket createTicket(Integer flatId, String title, String description, String priority, User user) {
        if (user == null) {
            throw new AccessDeniedException("Authentication required.");
        }

        Flat flat = flatRepository.findById(flatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found"));

        boolean hasActiveLease = leaseRepository.existsByFlatIdAndTenantIdAndStatusIgnoreCase(flatId, user.getUserId(), "ACTIVE");

        if (!hasActiveLease && !user.isAdmin()) {
            throw new AccessDeniedException("Unauthorized: You can only submit maintenance tickets for properties you actively lease.");
        }

        String normalizedPriority = (priority != null && !priority.isBlank()) ? priority.trim().toUpperCase() : "MEDIUM";
        if (!VALID_PRIORITIES.contains(normalizedPriority)) {
            throw new IllegalArgumentException("Invalid priority value.");
        }

        MaintenanceTicket ticket = new MaintenanceTicket(
                flatId,
                user.getUserId(),
                flat.getOwnerId(),
                title,
                description,
                normalizedPriority
        );
        return ticketRepository.save(ticket);
    }

    public MaintenanceTicket updateTicketStatus(Integer ticketId, String status, User user) {
        if (user == null) {
            throw new AccessDeniedException("Authentication required.");
        }

        String normalizedStatus = status != null ? status.trim().toUpperCase() : "";
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            throw new IllegalArgumentException("Invalid ticket status.");
        }

        MaintenanceTicket ticket = user.isAdmin()
                ? ticketRepository.findById(ticketId)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Maintenance ticket not found"))
                : ticketRepository.findByTicketIdAndOwnerId(ticketId, user.getUserId())
                        .orElseThrow(() -> ticketRepository.existsById(ticketId)
                                ? new AccessDeniedException("Unauthorized: You do not own the property associated with this ticket.")
                                : new ResponseStatusException(HttpStatus.NOT_FOUND, "Maintenance ticket not found"));

        ticket.setStatus(normalizedStatus);
        return ticketRepository.save(ticket);
    }
}
