package com.example.queuetokenmanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Venue Entity - Represents venues in the system
 * 
 * This entity stores venue information and manages the approval workflow.
 * Venues must be approved by ROOT_ADMIN before they can accept tokens.
 */
@Entity
@Table(name = "venues")
public class Venue {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Venue name is required")
    @Column(name = "venue_name", nullable = false)
    private String venueName;
    
    @NotBlank(message = "Description is required")
    @Column(length = 1000)
    private String description;
    
    @NotBlank(message = "Address is required")
    @Column(nullable = false)
    private String address;
    
    @Column(name = "phone_number")
    private String phoneNumber;
    
    @Column(name = "email")
    private String email;
    
    @Positive(message = "Capacity must be positive")
    @Column(nullable = false)
    private Integer capacity;
    
    @Column(name = "operating_hours")
    private String operatingHours;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VenueStatus status = VenueStatus.PENDING_APPROVAL;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venue_admin_id", nullable = false)
    private User venueAdmin;
    
    @OneToMany(mappedBy = "venue", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Token> tokens = new HashSet<>();
    
    @OneToMany(mappedBy = "venue", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Approval> approvals = new HashSet<>();
    
    // JPA Lifecycle methods
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Constructors
    public Venue() {}
    
    public Venue(String venueName, String description, String address, Integer capacity, User venueAdmin) {
        this.venueName = venueName;
        this.description = description;
        this.address = address;
        this.capacity = capacity;
        this.venueAdmin = venueAdmin;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getVenueName() {
        return venueName;
    }
    
    public void setVenueName(String venueName) {
        this.venueName = venueName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public Integer getCapacity() {
        return capacity;
    }
    
    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
    
    public String getOperatingHours() {
        return operatingHours;
    }
    
    public void setOperatingHours(String operatingHours) {
        this.operatingHours = operatingHours;
    }
    
    public VenueStatus getStatus() {
        return status;
    }
    
    public void setStatus(VenueStatus status) {
        this.status = status;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public User getVenueAdmin() {
        return venueAdmin;
    }
    
    public void setVenueAdmin(User venueAdmin) {
        this.venueAdmin = venueAdmin;
    }
    
    public Set<Token> getTokens() {
        return tokens;
    }
    
    public void setTokens(Set<Token> tokens) {
        this.tokens = tokens;
    }
    
    public Set<Approval> getApprovals() {
        return approvals;
    }
    
    public void setApprovals(Set<Approval> approvals) {
        this.approvals = approvals;
    }
    
    /**
     * Venue Status Enum - Tracks the approval status of venues
     */
    public enum VenueStatus {
        PENDING_APPROVAL,  // Waiting for ROOT_ADMIN approval
        APPROVED,          // Approved and can accept tokens
        REJECTED,          // Rejected by ROOT_ADMIN
        SUSPENDED          // Temporarily suspended
    }
}
