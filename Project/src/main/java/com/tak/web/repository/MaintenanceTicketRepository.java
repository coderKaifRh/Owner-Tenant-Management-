package com.tak.web.repository;

import com.tak.web.model.MaintenanceTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaintenanceTicketRepository extends JpaRepository<MaintenanceTicket, Integer> {
    List<MaintenanceTicket> findByTenantIdOrderByCreatedAtDesc(Integer tenantId);
    List<MaintenanceTicket> findByOwnerIdOrderByCreatedAtDesc(Integer ownerId);
    List<MaintenanceTicket> findByStatusOrderByCreatedAtDesc(String status);
    Optional<MaintenanceTicket> findByTicketIdAndOwnerId(Integer ticketId, Integer ownerId);
}
