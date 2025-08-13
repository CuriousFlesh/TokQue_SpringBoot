package com.example.queuetokenmanagement.repository;

import com.example.queuetokenmanagement.model.Approval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Approval Repository - Provides database operations for Approval entity
 * 
 * This repository handles approval-related queries including workflow tracking,
 * approver history, and status management.
 */
@Repository
public interface ApprovalRepository extends JpaRepository<Approval, Long> {
    
    /**
     * Find approvals by status
     */
    List<Approval> findByStatus(Approval.ApprovalStatus status);
    
    /**
     * Find approvals by venue
     */
    List<Approval> findByVenueId(Long venueId);
    
    /**
     * Find approvals by approver
     */
    List<Approval> findByApproverId(Long approverId);
    
    /**
     * Find approval by venue and status
     */
    Optional<Approval> findByVenueIdAndStatus(Long venueId, Approval.ApprovalStatus status);
    
    /**
     * Find latest approval for a venue
     */
    @Query("SELECT a FROM Approval a WHERE a.venue.id = :venueId ORDER BY a.createdAt DESC LIMIT 1")
    Optional<Approval> findLatestApprovalByVenue(@Param("venueId") Long venueId);
    
    /**
     * Find pending approvals
     */
    @Query("SELECT a FROM Approval a WHERE a.status = 'PENDING' ORDER BY a.createdAt ASC")
    List<Approval> findPendingApprovals();
    
    /**
     * Find approvals by approver and status
     */
    List<Approval> findByApproverIdAndStatus(Long approverId, Approval.ApprovalStatus status);
    
    /**
     * Count approvals by status
     */
    long countByStatus(Approval.ApprovalStatus status);
    
    /**
     * Count approvals by approver
     */
    long countByApproverId(Long approverId);
    
    /**
     * Find all approvals for a venue ordered by creation date
     */
    @Query("SELECT a FROM Approval a WHERE a.venue.id = :venueId ORDER BY a.createdAt DESC")
    List<Approval> findApprovalHistoryByVenue(@Param("venueId") Long venueId);
    
    /**
     * Find approvals created within a date range
     */
    @Query("SELECT a FROM Approval a WHERE a.createdAt BETWEEN :startDate AND :endDate ORDER BY a.createdAt DESC")
    List<Approval> findApprovalsByDateRange(@Param("startDate") java.time.LocalDateTime startDate, 
                                           @Param("endDate") java.time.LocalDateTime endDate);
    
    /**
     * Find approvals by approver within a date range
     */
    @Query("SELECT a FROM Approval a WHERE a.approver.id = :approverId AND a.createdAt BETWEEN :startDate AND :endDate ORDER BY a.createdAt DESC")
    List<Approval> findApprovalsByApproverAndDateRange(@Param("approverId") Long approverId,
                                                       @Param("startDate") java.time.LocalDateTime startDate,
                                                       @Param("endDate") java.time.LocalDateTime endDate);
}
