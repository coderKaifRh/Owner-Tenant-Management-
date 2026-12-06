package com.tak.web.model;

import jakarta.persistence.*;

@Entity
@Table(name = "flats")
public class Flat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "flat_id")
    private Integer flatId;

    @Column(name = "owner_id", nullable = false)
    private Integer ownerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", insertable = false, updatable = false)
    private User owner;

    @Column(name = "location")
    private String location;

    @Column(name = "rent")
    private Double rent;

    @Column(name = "size")
    private Integer size;

    @Column(name = "bedroom")
    private Integer bedroom;

    @Column(name = "washroom")
    private Integer washroom;

    @Column(name = "status")
    private String status = "Available";

    @Column(name = "title")
    private String title;

    @Column(name = "description", length = 1500)
    private String description;

    @Column(name = "currency", length = 10)
    private String currency = "USD";

    @Column(name = "area_unit", length = 10)
    private String areaUnit = "sqft";

    @Column(name = "approval_status", length = 30)
    private String approvalStatus = "PENDING_APPROVAL"; // "PENDING_APPROVAL", "APPROVED", "REJECTED"

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "featured")
    private Boolean featured = false;

    public Flat() {}

    public Flat(Integer ownerId, String location, Double rent, Integer size, Integer bedroom, Integer washroom) {
        this.ownerId = ownerId;
        this.location = location;
        this.rent = rent;
        this.size = size;
        this.bedroom = bedroom;
        this.washroom = washroom;
        this.status = "Available";
        this.approvalStatus = "PENDING_APPROVAL";
        this.currency = "USD";
        this.areaUnit = "sqft";
    }

    public Flat(Integer ownerId, String title, String location, Double rent, Integer size, Integer bedroom, Integer washroom, String currency, String areaUnit, String description) {
        this.ownerId = ownerId;
        this.title = title;
        this.location = location;
        this.rent = rent;
        this.size = size;
        this.bedroom = bedroom;
        this.washroom = washroom;
        this.currency = (currency != null && !currency.isBlank()) ? currency : "USD";
        this.areaUnit = (areaUnit != null && !areaUnit.isBlank()) ? areaUnit : "sqft";
        this.description = description;
        this.status = "Available";
        this.approvalStatus = "PENDING_APPROVAL";
    }

    public Integer getFlatId() { return flatId; }
    public void setFlatId(Integer flatId) { this.flatId = flatId; }

    public Integer getOwnerId() { return ownerId; }
    public void setOwnerId(Integer ownerId) { this.ownerId = ownerId; }

    public String getTitle() { return (title != null && !title.isBlank()) ? title : location + " Flat"; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCurrency() { return (currency != null && !currency.isBlank()) ? currency : "USD"; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getAreaUnit() { return (areaUnit != null && !areaUnit.isBlank()) ? areaUnit : "sqft"; }
    public void setAreaUnit(String areaUnit) { this.areaUnit = areaUnit; }

    public String getApprovalStatus() { return approvalStatus != null ? approvalStatus : "APPROVED"; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public Boolean getFeatured() { return featured != null && featured; }
    public void setFeatured(Boolean featured) { this.featured = featured; }

    public boolean isApproved() { return "APPROVED".equalsIgnoreCase(getApprovalStatus()); }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Double getRent() { return rent; }
    public void setRent(Double rent) { this.rent = rent; }

    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }

    public Integer getBedroom() { return bedroom; }
    public void setBedroom(Integer bedroom) { this.bedroom = bedroom; }

    public Integer getWashroom() { return washroom; }
    public void setWashroom(Integer washroom) { this.washroom = washroom; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public User getOwner() { return owner; }

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "flat_id")
    private java.util.List<FlatImage> images = new java.util.ArrayList<>();

    public java.util.List<FlatImage> getImages() { return images; }
    public void setImages(java.util.List<FlatImage> images) { this.images = images; }

    public void addImage(String imagePath) {
        if (images == null) {
            images = new java.util.ArrayList<>();
        }
        images.add(new FlatImage(this.flatId, imagePath));
    }

    public String getFirstImage() {
        if (images != null && !images.isEmpty()) {
            return images.get(0).getImagePath();
        }
        return null;
    }
}
