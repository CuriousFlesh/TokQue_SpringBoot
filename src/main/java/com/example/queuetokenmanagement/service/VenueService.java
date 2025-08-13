package com.example.queuetokenmanagement.service;

import com.example.queuetokenmanagement.model.Approval;
import com.example.queuetokenmanagement.model.User;
import com.example.queuetokenmanagement.model.Venue;
import com.example.queuetokenmanagement.repository.ApprovalRepository;
import com.example.queuetokenmanagement.repository.VenueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Venue Service - Business logic for venue management
 * 
 * This service handles venue-related operations including registration,
 * approval workflow, and venue management.
 */
@Service
@Transactional
public class VenueService {
    
    @Autowired
    private VenueRepository venueRepository;
    
    @Autowired
    private ApprovalRepository approvalRepository;
    
    @Autowired
    private UserService userService;
    
    /**
     * Register a new venue
     */
    public Venue registerVenue(Venue venue) {
        // Validate venue admin exists and is a VENUE_ADMIN
        Optional<User> venueAdmin = userService.findById(venue.getVenueAdmin().getId());
        if (venueAdmin.isEmpty()) {
            throw new RuntimeException("Venue admin not found");
        }
        
        if (venueAdmin.get().getRole() != User.UserRole.VENUE_ADMIN) {
            throw new RuntimeException("User must be a venue admin to register venues");
        }
        
        // Set initial status
        venue.setStatus(Venue.VenueStatus.PENDING_APPROVAL);
        venue.setIsActive(true);
        
        // Save venue
        Venue savedVenue = venueRepository.save(venue);
        
        // Create approval record
        Approval approval = new Approval(savedVenue, venueAdmin.get(), Approval.ApprovalStatus.PENDING);
        approvalRepository.save(approval);
        
        return savedVenue;
    }
    
    /**
     * Approve a venue
     */
    public Venue approveVenue(Long venueId, User approver, String notes) {
        Optional<Venue> venueOpt = venueRepository.findById(venueId);
        if (venueOpt.isEmpty()) {
            throw new RuntimeException("Venue not found");
        }
        
        Venue venue = venueOpt.get();
        venue.setStatus(Venue.VenueStatus.APPROVED);
        Venue updatedVenue = venueRepository.save(venue);
        
        // Create approval record
        Approval approval = new Approval(updatedVenue, approver, Approval.ApprovalStatus.APPROVED);
        approval.setApprovalNotes(notes);
        approvalRepository.save(approval);
        
        return updatedVenue;
    }
    
    /**
     * Reject a venue
     */
    public Venue rejectVenue(Long venueId, User approver, String notes) {
        Optional<Venue> venueOpt = venueRepository.findById(venueId);
        if (venueOpt.isEmpty()) {
            throw new RuntimeException("Venue not found");
        }
        
        Venue venue = venueOpt.get();
        venue.setStatus(Venue.VenueStatus.REJECTED);
        Venue updatedVenue = venueRepository.save(venue);
        
        // Create approval record
        Approval approval = new Approval(updatedVenue, approver, Approval.ApprovalStatus.REJECTED);
        approval.setApprovalNotes(notes);
        approvalRepository.save(approval);
        
        return updatedVenue;
    }
    
    /**
     * Suspend a venue
     */
    public Venue suspendVenue(Long venueId) {
        Optional<Venue> venueOpt = venueRepository.findById(venueId);
        if (venueOpt.isEmpty()) {
            throw new RuntimeException("Venue not found");
        }
        
        Venue venue = venueOpt.get();
        venue.setStatus(Venue.VenueStatus.SUSPENDED);
        return venueRepository.save(venue);
    }
    
    /**
     * Find venue by ID
     */
    public Optional<Venue> findById(Long id) {
        return venueRepository.findById(id);
    }
    
    /**
     * Get all venues
     */
    public List<Venue> getAllVenues() {
        return venueRepository.findAll();
    }
    
    /**
     * Get all active venues
     */
    public List<Venue> getActiveVenues() {
        return venueRepository.findByIsActiveTrue();
    }
    
    /**
     * Get approved venues
     */
    public List<Venue> getApprovedVenues() {
        return venueRepository.findApprovedVenues();
    }
    
    /**
     * Get venues by status
     */
    public List<Venue> getVenuesByStatus(Venue.VenueStatus status) {
        return venueRepository.findByStatus(status);
    }
    
    /**
     * Get venues pending approval
     */
    public List<Venue> getPendingApprovalVenues() {
        return venueRepository.findPendingApprovalVenues();
    }
    
    /**
     * Get venues by venue admin
     */
    public List<Venue> getVenuesByAdmin(Long adminId) {
        return venueRepository.findByVenueAdminId(adminId);
    }
    
    /**
     * Get active venues by venue admin
     */
    public List<Venue> getActiveVenuesByAdmin(Long adminId) {
        return venueRepository.findByVenueAdminIdAndIsActiveTrue(adminId);
    }
    
    /**
     * Search venues
     */
    public List<Venue> searchVenues(String searchTerm) {
        return venueRepository.searchVenues(searchTerm);
    }
    
    /**
     * Find venues by location
     */
    public List<Venue> findVenuesByLocation(String location) {
        return venueRepository.findVenuesByLocation(location);
    }
    
    /**
     * Find venues with minimum capacity
     */
    public List<Venue> findVenuesWithMinCapacity(Integer minCapacity) {
        return venueRepository.findVenuesWithMinCapacity(minCapacity);
    }
    
    /**
     * Update venue
     */
    public Venue updateVenue(Venue venue) {
        if (!venueRepository.existsById(venue.getId())) {
            throw new RuntimeException("Venue not found");
        }
        return venueRepository.save(venue);
    }
    
    /**
     * Delete venue
     */
    public void deleteVenue(Long venueId) {
        if (!venueRepository.existsById(venueId)) {
            throw new RuntimeException("Venue not found");
        }
        venueRepository.deleteById(venueId);
    }
    
    /**
     * Get venue statistics
     */
    public long getTotalVenues() {
        return venueRepository.count();
    }
    
    public long getActiveVenuesCount() {
        return venueRepository.countByIsActiveTrue();
    }
    
    public long getVenuesCountByStatus(Venue.VenueStatus status) {
        return venueRepository.countByStatus(status);
    }
    
    /**
     * Get approval history for a venue
     */
    public List<Approval> getApprovalHistory(Long venueId) {
        return approvalRepository.findApprovalHistoryByVenue(venueId);
    }
    
    /**
     * Get latest approval for a venue
     */
    public Optional<Approval> getLatestApproval(Long venueId) {
        return approvalRepository.findLatestApprovalByVenue(venueId);
    }
}
