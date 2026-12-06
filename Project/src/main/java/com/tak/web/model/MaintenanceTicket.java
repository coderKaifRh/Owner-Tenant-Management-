package com.tak.web.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "maintenance_tickets")
public class MaintenanceTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ticket_id")
    private Integer ticketId;

    @Column(name = "flat_id", nullable = false)
    private Integer flatId;

    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;

    @Column(name = "owner_id", nullable = false)
    private Integer ownerId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "priority")
    private String priority = "MEDIUM"; // "LOW", "MEDIUM", "HIGH", "EMERGENCY"

    @Column(name = "status")
    private String status = "OPEN"; // "OPEN", "IN_PROGRESS", "RESOLVED"

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public MaintenanceTicket() {}

    public MaintenanceTicket(Integer flatId, Integer tenantId, Integer ownerId, String title, String description, String priority) {
        this.flatId = flatId;
        this.tenantId = tenantId;
        this.ownerId = ownerId;
        this.title = title;
        this.description = description;
        this.priority = priority != null ? priority : "MEDIUM";
        this.status = "OPEN";
        this.createdAt = LocalDateTime.now();
    }

    public Integer getTicketId() { return ticketId; }
    public void setTicketId(Integer ticketId) { this.ticketId = ticketId; }

    public Integer getFlatId() { return flatId; }
    public void setFlatId(Integer flatId) { this.flatId = flatId; }

    public Integer getTenantId() { return tenantId; }
    public void setTenantId(Integer tenantId) { this.tenantId = tenantId; }

    public Integer getOwnerId() { return ownerId; }
    public void setOwnerId(Integer ownerId) { this.ownerId = ownerId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
