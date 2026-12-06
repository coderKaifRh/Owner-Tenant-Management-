package com.tak.web.repository;

import com.tak.web.model.LeaseAgreement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeaseAgreementRepository extends JpaRepository<LeaseAgreement, Integer> {
    List<LeaseAgreement> findByTenantId(Integer tenantId);
    List<LeaseAgreement> findByOwnerId(Integer ownerId);
    List<LeaseAgreement> findByFlatId(Integer flatId);
    Optional<LeaseAgreement> findByLeaseIdAndTenantId(Integer leaseId, Integer tenantId);
    Optional<LeaseAgreement> findByLeaseIdAndOwnerId(Integer leaseId, Integer ownerId);
    boolean existsByFlatIdAndTenantIdAndStatusIgnoreCase(Integer flatId, Integer tenantId, String status);
}
