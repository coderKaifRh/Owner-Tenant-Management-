package com.tak.web.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "lease_agreements")
public class LeaseAgreement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "lease_id")
    private Integer leaseId;

    @Column(name = "flat_id", nullable = false)
    private Integer flatId;

    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;

    @Column(name = "owner_id", nullable = false)
    private Integer ownerId;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "monthly_rent", nullable = false)
    private Double monthlyRent;

    @Column(name = "security_deposit")
    private Double securityDeposit;

    @Column(name = "currency", length = 10)
    private String currency = "USD";

    @Column(name = "status")
    private String status = "ACTIVE"; // "ACTIVE", "PENDING_SIGNATURE", "EXPIRED"

    @Column(name = "tenant_signed")
    private Boolean tenantSigned = true;

    @Column(name = "owner_signed")
    private Boolean ownerSigned = true;

    public LeaseAgreement() {}

    public LeaseAgreement(Integer flatId, Integer tenantId, Integer ownerId, LocalDate startDate, LocalDate endDate, Double monthlyRent, Double securityDeposit, String currency) {
        this.flatId = flatId;
        this.tenantId = tenantId;
        this.ownerId = ownerId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.monthlyRent = monthlyRent;
        this.securityDeposit = securityDeposit;
        this.currency = (currency != null && !currency.isBlank()) ? currency : "USD";
        this.status = "ACTIVE";
        this.tenantSigned = true;
        this.ownerSigned = true;
    }

    public Integer getLeaseId() { return leaseId; }
    public void setLeaseId(Integer leaseId) { this.leaseId = leaseId; }

    public Integer getFlatId() { return flatId; }
    public void setFlatId(Integer flatId) { this.flatId = flatId; }

    public Integer getTenantId() { return tenantId; }
    public void setTenantId(Integer tenantId) { this.tenantId = tenantId; }

    public Integer getOwnerId() { return ownerId; }
    public void setOwnerId(Integer ownerId) { this.ownerId = ownerId; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public Double getMonthlyRent() { return monthlyRent; }
    public void setMonthlyRent(Double monthlyRent) { this.monthlyRent = monthlyRent; }

    public Double getSecurityDeposit() { return securityDeposit; }
    public void setSecurityDeposit(Double securityDeposit) { this.securityDeposit = securityDeposit; }

    public String getCurrency() { return currency != null ? currency : "USD"; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Boolean getTenantSigned() { return tenantSigned; }
    public void setTenantSigned(Boolean tenantSigned) { this.tenantSigned = tenantSigned; }

    public Boolean getOwnerSigned() { return ownerSigned; }
    public void setOwnerSigned(Boolean ownerSigned) { this.ownerSigned = ownerSigned; }
}
