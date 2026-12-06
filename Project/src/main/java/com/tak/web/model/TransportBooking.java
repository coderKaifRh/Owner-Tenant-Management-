package com.tak.web.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transport_bookings")
public class TransportBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "customer_phone", nullable = false)
    private String customerPhone;

    @Column(name = "customer_email")
    private String customerEmail;

    @Column(name = "pickup_address", nullable = false, length = 500)
    private String pickupAddress;

    @Column(name = "destination_address", nullable = false, length = 500)
    private String destinationAddress;

    @Column(name = "moving_date", nullable = false)
    private LocalDate movingDate;

    @Column(name = "moving_time_slot", nullable = false)
    private String movingTimeSlot; // e.g. "Morning (8 AM - 12 PM)"

    @Column(name = "truck_size", nullable = false)
    private String truckSize; // "Small", "Medium", "Large"

    @Column(name = "workers_count", nullable = false)
    private Integer workersCount = 2;

    @Column(name = "estimated_distance_km")
    private Double estimatedDistanceKm = 10.0;

    @Column(name = "currency", nullable = false, length = 10)
    private String currency = "USD";

    @Column(name = "total_cost", nullable = false)
    private Double totalCost = 0.0;

    @Column(name = "status", nullable = false, length = 30)
    private String status = "PENDING"; // PENDING, CONFIRMED, ASSIGNED, COMPLETED, CANCELLED

    @Column(name = "assigned_partner")
    private String assignedPartner; // Name of driver/fleet company

    @Column(name = "special_instructions", length = 1000)
    private String specialInstructions;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public TransportBooking() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }

    public String getDestinationAddress() { return destinationAddress; }
    public void setDestinationAddress(String destinationAddress) { this.destinationAddress = destinationAddress; }

    public LocalDate getMovingDate() { return movingDate; }
    public void setMovingDate(LocalDate movingDate) { this.movingDate = movingDate; }

    public String getMovingTimeSlot() { return movingTimeSlot; }
    public void setMovingTimeSlot(String movingTimeSlot) { this.movingTimeSlot = movingTimeSlot; }

    public String getTruckSize() { return truckSize; }
    public void setTruckSize(String truckSize) { this.truckSize = truckSize; }

    public Integer getWorkersCount() { return workersCount; }
    public void setWorkersCount(Integer workersCount) { this.workersCount = workersCount; }

    public Double getEstimatedDistanceKm() { return estimatedDistanceKm; }
    public void setEstimatedDistanceKm(Double estimatedDistanceKm) { this.estimatedDistanceKm = estimatedDistanceKm; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public Double getTotalCost() { return totalCost; }
    public void setTotalCost(Double totalCost) { this.totalCost = totalCost; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAssignedPartner() { return assignedPartner; }
    public void setAssignedPartner(String assignedPartner) { this.assignedPartner = assignedPartner; }

    public String getSpecialInstructions() { return specialInstructions; }
    public void setSpecialInstructions(String specialInstructions) { this.specialInstructions = specialInstructions; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
