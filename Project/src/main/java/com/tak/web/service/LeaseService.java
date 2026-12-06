package com.tak.web.service;

import com.tak.web.model.Flat;
import com.tak.web.model.LeaseAgreement;
import com.tak.web.model.User;
import com.tak.web.repository.FlatRepository;
import com.tak.web.repository.LeaseAgreementRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Service
public class LeaseService {

    public record LeaseViewModel(Flat flat, double deposit, LocalDate startDate, LocalDate endDate) {}

    private final LeaseAgreementRepository leaseRepository;
    private final FlatRepository flatRepository;

    public LeaseService(LeaseAgreementRepository leaseRepository, FlatRepository flatRepository) {
        this.leaseRepository = leaseRepository;
        this.flatRepository = flatRepository;
    }

    public LeaseViewModel prepareLeasePreview(Integer flatId, User user) {
        Flat flat = flatRepository.findById(flatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found"));

        if (!flat.isApproved() || !"Available".equalsIgnoreCase(flat.getStatus())) {
            throw new AccessDeniedException("Property is not available for leasing.");
        }
        if (flat.getOwnerId() != null && flat.getOwnerId().equals(user.getUserId())) {
            throw new AccessDeniedException("Owners cannot lease their own property.");
        }

        double deposit = (flat.getRent() != null ? flat.getRent() : 0.0) * 2.0;
        LocalDate start = LocalDate.now();
        return new LeaseViewModel(flat, deposit, start, start.plusMonths(12));
    }

    @Transactional(readOnly = true)
    public LeaseViewModel getLeaseForParticipant(Integer leaseId, User user) {
        if (user == null) {
            throw new AccessDeniedException("Authentication required.");
        }
        LeaseAgreement lease;
        if (user.isAdmin()) {
            lease = leaseRepository.findById(leaseId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lease agreement not found"));
        } else {
            lease = leaseRepository.findByLeaseIdAndTenantId(leaseId, user.getUserId())
                    .or(() -> leaseRepository.findByLeaseIdAndOwnerId(leaseId, user.getUserId()))
                    .orElseThrow(() -> leaseRepository.existsById(leaseId)
                            ? new AccessDeniedException("Unauthorized: You are not a party to this lease agreement.")
                            : new ResponseStatusException(HttpStatus.NOT_FOUND, "Lease agreement not found"));
        }

        Flat flat = flatRepository.findDetailedByFlatId(lease.getFlatId())
                .or(() -> flatRepository.findById(lease.getFlatId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Associated property not found"));

        double deposit = lease.getSecurityDeposit() != null ? lease.getSecurityDeposit() : 0.0;
        return new LeaseViewModel(flat, deposit, lease.getStartDate(), lease.getEndDate());
    }

    @Transactional
    public LeaseAgreement signLease(Integer flatId, User user) {
        if (user == null || (!user.isTenant() && !user.isAdmin())) {
            throw new AccessDeniedException("Tenant or Admin role required to sign leases.");
        }

        Flat flat = flatRepository.findById(flatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found"));

        if (!flat.isApproved()) {
            throw new IllegalStateException("Cannot lease a property that is pending approval.");
        }
        if (!"Available".equalsIgnoreCase(flat.getStatus())) {
            throw new IllegalStateException("This property is no longer available.");
        }
        if (flat.getOwnerId() != null && flat.getOwnerId().equals(user.getUserId())) {
            throw new AccessDeniedException("Property owners cannot sign a tenant lease for their own flat.");
        }

        LeaseAgreement lease = new LeaseAgreement(
                flatId,
                user.getUserId(),
                flat.getOwnerId(),
                LocalDate.now(),
                LocalDate.now().plusMonths(12),
                flat.getRent(),
                flat.getRent() * 2.0,
                flat.getCurrency()
        );
        LeaseAgreement saved = leaseRepository.save(lease);
        flat.setStatus("Rented");
        flatRepository.save(flat);
        return saved;
    }
}
