package com.tak.web.service;

import com.tak.web.model.Flat;
import com.tak.web.model.LeaseAgreement;
import com.tak.web.model.MaintenanceTicket;
import com.tak.web.model.User;
import com.tak.web.repository.FlatRepository;
import com.tak.web.repository.LeaseAgreementRepository;
import com.tak.web.repository.MaintenanceTicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LeaseAndMaintenanceServiceTest {

    private LeaseAgreementRepository leaseRepository;
    private FlatRepository flatRepository;
    private MaintenanceTicketRepository ticketRepository;
    private LeaseService leaseService;
    private MaintenanceService maintenanceService;

    private User tenant;
    private User intruder;
    private User owner;

    @BeforeEach
    void setUp() {
        leaseRepository = mock(LeaseAgreementRepository.class);
        flatRepository = mock(FlatRepository.class);
        ticketRepository = mock(MaintenanceTicketRepository.class);
        leaseService = new LeaseService(leaseRepository, flatRepository);
        maintenanceService = new MaintenanceService(ticketRepository, flatRepository, leaseRepository);

        tenant = new User("tenant1", "hash", "Tenant");
        tenant.setUserId(5);

        intruder = new User("tenant2", "hash", "Tenant");
        intruder.setUserId(99);

        owner = new User("owner1", "hash", "Owner");
        owner.setUserId(2);
    }

    @Test
    void getLeaseForParticipant_rejectsThirdPartyAccess() {
        when(leaseRepository.findByLeaseIdAndTenantId(77, 99)).thenReturn(Optional.empty());
        when(leaseRepository.findByLeaseIdAndOwnerId(77, 99)).thenReturn(Optional.empty());
        when(leaseRepository.existsById(77)).thenReturn(true);

        assertThrows(AccessDeniedException.class, () -> leaseService.getLeaseForParticipant(77, intruder));
        verify(leaseRepository, never()).findById(any());
    }

    @Test
    void getLeaseForParticipant_allowsTenantParticipant() {
        LeaseAgreement lease = new LeaseAgreement(1, 5, 2, LocalDate.now(), LocalDate.now().plusYears(1), 2000.0, 4000.0, "USD");
        lease.setLeaseId(77);
        Flat flat = new Flat(2, "London", 2000.0, 900, 2, 1);
        flat.setFlatId(1);

        when(leaseRepository.findByLeaseIdAndTenantId(77, 5)).thenReturn(Optional.of(lease));
        when(flatRepository.findDetailedByFlatId(1)).thenReturn(Optional.of(flat));

        LeaseService.LeaseViewModel view = leaseService.getLeaseForParticipant(77, tenant);
        assertEquals(4000.0, view.deposit());
        assertEquals("London", view.flat().getLocation());
    }

    @Test
    void signLease_marksFlatRentedForTenant() {
        Flat flat = new Flat(2, "Dubai", 5000.0, 1400, 2, 2);
        flat.setFlatId(12);
        flat.setApprovalStatus("APPROVED");
        flat.setStatus("Available");

        when(flatRepository.findById(12)).thenReturn(Optional.of(flat));
        when(leaseRepository.save(any(LeaseAgreement.class))).thenAnswer(inv -> inv.getArgument(0));
        when(flatRepository.save(any(Flat.class))).thenAnswer(inv -> inv.getArgument(0));

        LeaseAgreement signed = leaseService.signLease(12, tenant);
        assertEquals(10000.0, signed.getSecurityDeposit());
        assertEquals("Rented", flat.getStatus());
    }

    @Test
    void maintenanceCreateTicket_rejectsWithoutActiveLease() {
        Flat flat = new Flat(2, "Dubai", 5000.0, 1400, 2, 2);
        flat.setFlatId(12);

        when(flatRepository.findById(12)).thenReturn(Optional.of(flat));
        when(leaseRepository.existsByFlatIdAndTenantIdAndStatusIgnoreCase(12, 99, "ACTIVE")).thenReturn(false);

        assertThrows(AccessDeniedException.class, () ->
                maintenanceService.createTicket(12, "Leaking pipe", "Kitchen sink", "HIGH", intruder));
    }

    @Test
    void maintenanceCreateTicket_allowsActiveTenantLease() {
        Flat flat = new Flat(2, "Dubai", 5000.0, 1400, 2, 2);
        flat.setFlatId(12);

        when(flatRepository.findById(12)).thenReturn(Optional.of(flat));
        when(leaseRepository.existsByFlatIdAndTenantIdAndStatusIgnoreCase(12, 5, "ACTIVE")).thenReturn(true);
        when(ticketRepository.save(any(MaintenanceTicket.class))).thenAnswer(inv -> inv.getArgument(0));

        MaintenanceTicket ticket = maintenanceService.createTicket(12, "AC Filter", "Needs replacement", "low", tenant);
        assertEquals("LOW", ticket.getPriority());
        assertEquals(2, ticket.getOwnerId());
    }

    @Test
    void maintenanceUpdateStatus_rejectsNonOwner() {
        when(ticketRepository.findByTicketIdAndOwnerId(30, 99)).thenReturn(Optional.empty());
        when(ticketRepository.existsById(30)).thenReturn(true);

        assertThrows(AccessDeniedException.class, () ->
                maintenanceService.updateTicketStatus(30, "RESOLVED", intruder));
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void maintenanceUpdateStatus_allowsOwner() {
        MaintenanceTicket ticket = new MaintenanceTicket(12, 5, 2, "Leaking pipe", "Details", "HIGH");
        ticket.setTicketId(30);

        when(ticketRepository.findByTicketIdAndOwnerId(30, 2)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(MaintenanceTicket.class))).thenAnswer(inv -> inv.getArgument(0));

        MaintenanceTicket updated = maintenanceService.updateTicketStatus(30, "resolved", owner);
        assertEquals("RESOLVED", updated.getStatus());
    }
}
