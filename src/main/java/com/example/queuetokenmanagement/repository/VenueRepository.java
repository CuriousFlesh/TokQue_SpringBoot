package com.example.queuetokenmanagement.repository;

import com.example.queuetokenmanagement.model.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Venue Repository - Provides database operations for Venue entity
 * 
 * This repository handles venue-related queries including approval status,
 * venue admin relationships, and search functionality.
 */
@Repository
public interface VenueRepository extends JpaRepository<Venue, Long> {
    
    /**
     * Find venues by status
     */
    List<Venue> findByStatus(Venue.VenueStatus status);
    
    /**
     * Find active venues
     */
    List<Venue> findByIsActiveTrue();
    
    /**
     * Find approved and active venues
     */
    List<Venue> findByStatusAndIsActiveTrue(Venue.VenueStatus status);
    
    /**
     * Find venues by venue admin
     */
    List<Venue> findByVenueAdminId(Long venueAdminId);
    
    /**
     * Find active venues by venue admin
     */
    List<Venue> findByVenueAdminIdAndIsActiveTrue(Long venueAdminId);
    
    /**
     * Find venues pending approval
     */
    @Query("SELECT v FROM Venue v WHERE v.status = 'PENDING_APPROVAL' AND v.isActive = true")
    List<Venue> findPendingApprovalVenues();
    
    /**
     * Find approved venues
     */
    @Query("SELECT v FROM Venue v WHERE v.status = 'APPROVED' AND v.isActive = true")
    List<Venue> findApprovedVenues();
    
    /**
     * Search venues by name or description
     */
    @Query("SELECT v FROM Venue v WHERE (v.venueName LIKE %:searchTerm% OR v.description LIKE %:searchTerm%) AND v.isActive = true")
    List<Venue> searchVenues(@Param("searchTerm") String searchTerm);
    
    /**
     * Find venues by location (address contains)
     */
    @Query("SELECT v FROM Venue v WHERE v.address LIKE %:location% AND v.isActive = true")
    List<Venue> findVenuesByLocation(@Param("location") String location);
    
    /**
     * Count venues by status
     */
    long countByStatus(Venue.VenueStatus status);
    
    /**
     * Count active venues
     */
    long countByIsActiveTrue();
    
    /**
     * Find venues with capacity greater than specified
     */
    @Query("SELECT v FROM Venue v WHERE v.capacity >= :minCapacity AND v.status = 'APPROVED' AND v.isActive = true")
    List<Venue> findVenuesWithMinCapacity(@Param("minCapacity") Integer minCapacity);
    
    /**
     * Find venues by venue admin and status
     */
    List<Venue> findByVenueAdminIdAndStatus(Long venueAdminId, Venue.VenueStatus status);
}
