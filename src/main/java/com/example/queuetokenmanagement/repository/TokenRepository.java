package com.example.queuetokenmanagement.repository;

import com.example.queuetokenmanagement.model.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Token Repository - Provides database operations for Token entity
 * 
 * This repository handles token-related queries including queue management,
 * status tracking, and date/time-based operations.
 */
@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {
    
    /**
     * Find token by token number
     */
    Optional<Token> findByTokenNumber(String tokenNumber);
    
    /**
     * Find tokens by user
     */
    List<Token> findByUserId(Long userId);
    
    /**
     * Find tokens by venue
     */
    List<Token> findByVenueId(Long venueId);
    
    /**
     * Find tokens by status
     */
    List<Token> findByStatus(Token.TokenStatus status);
    
    /**
     * Find tokens by user and status
     */
    List<Token> findByUserIdAndStatus(Long userId, Token.TokenStatus status);
    
    /**
     * Find tokens by venue and status
     */
    List<Token> findByVenueIdAndStatus(Long venueId, Token.TokenStatus status);
    
    /**
     * Find tokens by booking date
     */
    List<Token> findByBookingDate(LocalDate bookingDate);
    
    /**
     * Find tokens by venue and booking date
     */
    List<Token> findByVenueIdAndBookingDate(Long venueId, LocalDate bookingDate);
    
    /**
     * Find tokens by venue, booking date, and status
     */
    List<Token> findByVenueIdAndBookingDateAndStatus(Long venueId, LocalDate bookingDate, Token.TokenStatus status);
    
    /**
     * Find pending tokens for a venue ordered by booking time
     */
    @Query("SELECT t FROM Token t WHERE t.venue.id = :venueId AND t.status = 'PENDING' AND t.bookingDate = :date ORDER BY t.bookingTime ASC")
    List<Token> findPendingTokensByVenueAndDate(@Param("venueId") Long venueId, @Param("date") LocalDate date);
    
    /**
     * Find next token in queue for a venue
     */
    @Query("SELECT t FROM Token t WHERE t.venue.id = :venueId AND t.status = 'PENDING' AND t.bookingDate = :date ORDER BY t.bookingTime ASC LIMIT 1")
    Optional<Token> findNextTokenInQueue(@Param("venueId") Long venueId, @Param("date") LocalDate date);
    
    /**
     * Count tokens by status for a venue
     */
    @Query("SELECT COUNT(t) FROM Token t WHERE t.venue.id = :venueId AND t.status = :status")
    long countByVenueIdAndStatus(@Param("venueId") Long venueId, @Param("status") Token.TokenStatus status);
    
    /**
     * Count tokens by status for a user
     */
    @Query("SELECT COUNT(t) FROM Token t WHERE t.user.id = :userId AND t.status = :status")
    long countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Token.TokenStatus status);
    
    /**
     * Count tokens by status
     */
    long countByStatus(Token.TokenStatus status);
    
    /**
     * Find tokens within a time range for a venue
     */
    @Query("SELECT t FROM Token t WHERE t.venue.id = :venueId AND t.bookingDate = :date AND t.bookingTime BETWEEN :startTime AND :endTime")
    List<Token> findTokensByVenueAndTimeRange(@Param("venueId") Long venueId, 
                                             @Param("date") LocalDate date,
                                             @Param("startTime") LocalTime startTime,
                                             @Param("endTime") LocalTime endTime);
    
    /**
     * Find today's tokens for a venue
     */
    @Query("SELECT t FROM Token t WHERE t.venue.id = :venueId AND t.bookingDate = CURRENT_DATE ORDER BY t.bookingTime ASC")
    List<Token> findTodayTokensByVenue(@Param("venueId") Long venueId);
    
    /**
     * Find upcoming tokens for a user
     */
    @Query("SELECT t FROM Token t WHERE t.user.id = :userId AND t.bookingDate >= CURRENT_DATE AND t.status IN ('PENDING', 'IN_PROGRESS') ORDER BY t.bookingDate ASC, t.bookingTime ASC")
    List<Token> findUpcomingTokensByUser(@Param("userId") Long userId);
    
    /**
     * Find completed tokens for a user
     */
    @Query("SELECT t FROM Token t WHERE t.user.id = :userId AND t.status = 'COMPLETED' ORDER BY t.bookingDate DESC, t.bookingTime DESC")
    List<Token> findCompletedTokensByUser(@Param("userId") Long userId);
    
    /**
     * Check if user has active token for a venue on a specific date
     */
    @Query("SELECT COUNT(t) > 0 FROM Token t WHERE t.user.id = :userId AND t.venue.id = :venueId AND t.bookingDate = :date AND t.status IN ('PENDING', 'IN_PROGRESS')")
    boolean hasActiveToken(@Param("userId") Long userId, @Param("venueId") Long venueId, @Param("date") LocalDate date);
    
    /**
     * Get queue position for a token
     */
    @Query("SELECT COUNT(t) FROM Token t WHERE t.venue.id = :venueId AND t.bookingDate = :date AND t.status = 'PENDING' AND t.bookingTime <= :bookingTime")
    long getQueuePosition(@Param("venueId") Long venueId, @Param("date") LocalDate date, @Param("bookingTime") LocalTime bookingTime);
}
