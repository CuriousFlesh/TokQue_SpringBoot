package com.example.queuetokenmanagement.controller;

import com.example.queuetokenmanagement.dto.ApiResponse;
import com.example.queuetokenmanagement.dto.VenueRegistrationRequest;
import com.example.queuetokenmanagement.model.User;
import com.example.queuetokenmanagement.model.Venue;
import com.example.queuetokenmanagement.service.UserService;
import com.example.queuetokenmanagement.service.VenueService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Venue Controller - Handles venue management operations
 */
@RestController
@RequestMapping("/venues")
@CrossOrigin(origins = "*")
public class VenueController {

    @Autowired
    private VenueService venueService;
    
    @Autowired
    private UserService userService;

    /**
     * Register a new venue
     */
    @PostMapping
    public ResponseEntity<?> registerVenue(@Valid @RequestBody VenueRegistrationRequest request) {
        try {
            // Get current authenticated user
            String username = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getName();
            User venueAdmin = userService.findByUsername(username).orElseThrow(() -> 
                new RuntimeException("Current user not found"));
            
            Venue venue = new Venue();
            venue.setVenueName(request.getVenueName());
            venue.setDescription(request.getDescription());
            venue.setAddress(request.getAddress());
            venue.setPhoneNumber(request.getPhoneNumber());
            venue.setEmail(request.getEmail());
            venue.setCapacity(request.getCapacity());
            venue.setOperatingHours(request.getOperatingHours());
            venue.setVenueAdmin(venueAdmin);
            
            Venue registeredVenue = venueService.registerVenue(venue);
            return ResponseEntity.ok(ApiResponse.success("Venue registered successfully and pending approval", registeredVenue));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get all venues
     */
    @GetMapping
    public ResponseEntity<?> getAllVenues() {
        List<Venue> venues = venueService.getAllVenues();
        return ResponseEntity.ok(ApiResponse.success("Venues retrieved successfully", venues));
    }

    /**
     * Get approved venues only
     */
    @GetMapping("/approved")
    public ResponseEntity<?> getApprovedVenues() {
        List<Venue> venues = venueService.getApprovedVenues();
        return ResponseEntity.ok(ApiResponse.success("Approved venues retrieved successfully", venues));
    }

    /**
     * Get venue by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getVenueById(@PathVariable Long id) {
        try {
            Venue venue = venueService.findById(id).orElseThrow(() -> 
                new RuntimeException("Venue not found"));
            return ResponseEntity.ok(ApiResponse.success("Venue retrieved successfully", venue));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get venues by status (Admin only)
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<?> getVenuesByStatus(@PathVariable String status) {
        try {
            List<Venue> venues = venueService.getVenuesByStatus(Venue.VenueStatus.valueOf(status.toUpperCase()));
            return ResponseEntity.ok(ApiResponse.success("Venues retrieved successfully", venues));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get pending approval venues (Admin only)
     */
    @GetMapping("/pending")
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<?> getPendingApprovalVenues() {
        List<Venue> venues = venueService.getPendingApprovalVenues();
        return ResponseEntity.ok(ApiResponse.success("Pending venues retrieved successfully", venues));
    }

    /**
     * Search venues
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchVenues(@RequestParam String query) {
        List<Venue> venues = venueService.searchVenues(query);
        return ResponseEntity.ok(ApiResponse.success("Venues found", venues));
    }

    /**
     * Approve venue (Admin only)
     */
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<?> approveVenue(@PathVariable Long id, @RequestParam(required = false) String notes) {
        try {
            // Get current authenticated user
            String username = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getName();
            User approver = userService.findByUsername(username).orElseThrow(() -> 
                new RuntimeException("Current user not found"));
            Venue venue = venueService.approveVenue(id, approver, notes);
            return ResponseEntity.ok(ApiResponse.success("Venue approved successfully", venue));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Reject venue (Admin only)
     */
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<?> rejectVenue(@PathVariable Long id, @RequestParam(required = false) String notes) {
        try {
            // Get current authenticated user
            String username = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getName();
            User approver = userService.findByUsername(username).orElseThrow(() -> 
                new RuntimeException("Current user not found"));
            Venue venue = venueService.rejectVenue(id, approver, notes);
            return ResponseEntity.ok(ApiResponse.success("Venue rejected successfully", venue));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Suspend venue (Admin only)
     */
    @PutMapping("/{id}/suspend")
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<?> suspendVenue(@PathVariable Long id, @RequestParam(required = false) String notes) {
        try {
            Venue venue = venueService.suspendVenue(id);
            return ResponseEntity.ok(ApiResponse.success("Venue suspended successfully", venue));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Update venue
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateVenue(@PathVariable Long id, @Valid @RequestBody VenueRegistrationRequest request) {
        try {
            Venue existingVenue = venueService.findById(id).orElseThrow(() -> 
                new RuntimeException("Venue not found"));
            
            existingVenue.setVenueName(request.getVenueName());
            existingVenue.setDescription(request.getDescription());
            existingVenue.setAddress(request.getAddress());
            existingVenue.setPhoneNumber(request.getPhoneNumber());
            existingVenue.setEmail(request.getEmail());
            existingVenue.setCapacity(request.getCapacity());
            existingVenue.setOperatingHours(request.getOperatingHours());
            
            Venue updatedVenue = venueService.updateVenue(existingVenue);
            return ResponseEntity.ok(ApiResponse.success("Venue updated successfully", updatedVenue));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Delete venue (Admin only)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<?> deleteVenue(@PathVariable Long id) {
        try {
            venueService.deleteVenue(id);
            return ResponseEntity.ok(ApiResponse.success("Venue deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get venue statistics (Admin only)
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<?> getVenueStats() {
        long totalVenues = venueService.getTotalVenues();
        long approvedVenues = venueService.getVenuesCountByStatus(Venue.VenueStatus.APPROVED);
        long pendingVenues = venueService.getVenuesCountByStatus(Venue.VenueStatus.PENDING_APPROVAL);
        long suspendedVenues = venueService.getVenuesCountByStatus(Venue.VenueStatus.SUSPENDED);

        return ResponseEntity.ok(ApiResponse.success("Venue statistics", 
            new VenueStats(totalVenues, approvedVenues, pendingVenues, suspendedVenues)));
    }

    // Inner class for venue statistics
    public static class VenueStats {
        private long totalVenues;
        private long approvedVenues;
        private long pendingVenues;
        private long suspendedVenues;

        public VenueStats(long totalVenues, long approvedVenues, long pendingVenues, long suspendedVenues) {
            this.totalVenues = totalVenues;
            this.approvedVenues = approvedVenues;
            this.pendingVenues = pendingVenues;
            this.suspendedVenues = suspendedVenues;
        }

        // Getters
        public long getTotalVenues() { return totalVenues; }
        public long getApprovedVenues() { return approvedVenues; }
        public long getPendingVenues() { return pendingVenues; }
        public long getSuspendedVenues() { return suspendedVenues; }
    }
}
