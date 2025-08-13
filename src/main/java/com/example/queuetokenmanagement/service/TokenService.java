package com.example.queuetokenmanagement.service;

import com.example.queuetokenmanagement.model.Token;
import com.example.queuetokenmanagement.model.User;
import com.example.queuetokenmanagement.model.Venue;
import com.example.queuetokenmanagement.repository.TokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Token Service - Business logic for token management
 * 
 * This service handles token-related operations including booking,
 * queue management, and status updates.
 */
@Service
@Transactional
public class TokenService {
    
    @Autowired
    private TokenRepository tokenRepository;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private VenueService venueService;
    
    /**
     * Book a new token
     */
    public Token bookToken(Long userId, Long venueId, LocalDate bookingDate, LocalTime bookingTime, String notes) {
        // Validate user exists
        Optional<User> user = userService.findById(userId);
        if (user.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        
        // Validate venue exists and is approved
        Optional<Venue> venue = venueService.findById(venueId);
        if (venue.isEmpty()) {
            throw new RuntimeException("Venue not found");
        }
        
        if (venue.get().getStatus() != Venue.VenueStatus.APPROVED) {
            throw new RuntimeException("Venue is not approved for token booking");
        }
        
        // Check if user already has an active token for this venue on this date
        if (tokenRepository.hasActiveToken(userId, venueId, bookingDate)) {
            throw new RuntimeException("User already has an active token for this venue on this date");
        }
        
        // Create new token
        Token token = new Token(bookingDate, bookingTime, user.get(), venue.get());
        token.setNotes(notes);
        
        // Calculate estimated wait time based on queue position
        long queuePosition = tokenRepository.getQueuePosition(venueId, bookingDate, bookingTime);
        int estimatedWaitTime = (int) (queuePosition * 15); // Assume 15 minutes per person
        token.setEstimatedWaitTime(estimatedWaitTime);
        
        return tokenRepository.save(token);
    }
    
    /**
     * Get token by ID
     */
    public Optional<Token> findById(Long id) {
        return tokenRepository.findById(id);
    }
    
    /**
     * Get token by token number
     */
    public Optional<Token> findByTokenNumber(String tokenNumber) {
        return tokenRepository.findByTokenNumber(tokenNumber);
    }
    
    /**
     * Get all tokens
     */
    public List<Token> getAllTokens() {
        return tokenRepository.findAll();
    }
    
    /**
     * Get tokens by user
     */
    public List<Token> getTokensByUser(Long userId) {
        return tokenRepository.findByUserId(userId);
    }
    
    /**
     * Get tokens by venue
     */
    public List<Token> getTokensByVenue(Long venueId) {
        return tokenRepository.findByVenueId(venueId);
    }
    
    /**
     * Get tokens by status
     */
    public List<Token> getTokensByStatus(Token.TokenStatus status) {
        return tokenRepository.findByStatus(status);
    }
    
    /**
     * Get tokens by user and status
     */
    public List<Token> getTokensByUserAndStatus(Long userId, Token.TokenStatus status) {
        return tokenRepository.findByUserIdAndStatus(userId, status);
    }
    
    /**
     * Get tokens by venue and status
     */
    public List<Token> getTokensByVenueAndStatus(Long venueId, Token.TokenStatus status) {
        return tokenRepository.findByVenueIdAndStatus(venueId, status);
    }
    
    /**
     * Get tokens by booking date
     */
    public List<Token> getTokensByDate(LocalDate date) {
        return tokenRepository.findByBookingDate(date);
    }
    
    /**
     * Get tokens by venue and date
     */
    public List<Token> getTokensByVenueAndDate(Long venueId, LocalDate date) {
        return tokenRepository.findByVenueIdAndBookingDate(venueId, date);
    }
    
    /**
     * Get today's tokens for a venue
     */
    public List<Token> getTodayTokensByVenue(Long venueId) {
        return tokenRepository.findTodayTokensByVenue(venueId);
    }
    
    /**
     * Get upcoming tokens for a user
     */
    public List<Token> getUpcomingTokensByUser(Long userId) {
        return tokenRepository.findUpcomingTokensByUser(userId);
    }
    
    /**
     * Get completed tokens for a user
     */
    public List<Token> getCompletedTokensByUser(Long userId) {
        return tokenRepository.findCompletedTokensByUser(userId);
    }
    
    /**
     * Get next token in queue for a venue
     */
    public Optional<Token> getNextTokenInQueue(Long venueId, LocalDate date) {
        return tokenRepository.findNextTokenInQueue(venueId, date);
    }
    
    /**
     * Get pending tokens for a venue ordered by booking time
     */
    public List<Token> getPendingTokensByVenue(Long venueId, LocalDate date) {
        return tokenRepository.findPendingTokensByVenueAndDate(venueId, date);
    }
    
    /**
     * Update token status
     */
    public Token updateTokenStatus(Long tokenId, Token.TokenStatus status) {
        Optional<Token> tokenOpt = tokenRepository.findById(tokenId);
        if (tokenOpt.isEmpty()) {
            throw new RuntimeException("Token not found");
        }
        
        Token token = tokenOpt.get();
        token.setStatus(status);
        return tokenRepository.save(token);
    }
    
    /**
     * Update token notes
     */
    public Token updateTokenNotes(Long tokenId, String notes) {
        Optional<Token> tokenOpt = tokenRepository.findById(tokenId);
        if (tokenOpt.isEmpty()) {
            throw new RuntimeException("Token not found");
        }
        
        Token token = tokenOpt.get();
        token.setNotes(notes);
        return tokenRepository.save(token);
    }
    
    /**
     * Cancel token
     */
    public Token cancelToken(Long tokenId) {
        return updateTokenStatus(tokenId, Token.TokenStatus.CANCELLED);
    }
    
    /**
     * Mark token as completed
     */
    public Token completeToken(Long tokenId) {
        return updateTokenStatus(tokenId, Token.TokenStatus.COMPLETED);
    }
    
    /**
     * Mark token as in progress
     */
    public Token startToken(Long tokenId) {
        return updateTokenStatus(tokenId, Token.TokenStatus.IN_PROGRESS);
    }
    
    /**
     * Mark token as no show
     */
    public Token markTokenAsNoShow(Long tokenId) {
        return updateTokenStatus(tokenId, Token.TokenStatus.NO_SHOW);
    }
    
    /**
     * Delete token
     */
    public void deleteToken(Long tokenId) {
        if (!tokenRepository.existsById(tokenId)) {
            throw new RuntimeException("Token not found");
        }
        tokenRepository.deleteById(tokenId);
    }
    
    /**
     * Get queue position for a token
     */
    public long getQueuePosition(Long venueId, LocalDate date, LocalTime time) {
        return tokenRepository.getQueuePosition(venueId, date, time);
    }
    
    /**
     * Get token statistics
     */
    public long getTotalTokens() {
        return tokenRepository.count();
    }
    
    public long getTokensCountByStatus(Token.TokenStatus status) {
        return tokenRepository.countByStatus(status);
    }
    
    public long getTokensCountByVenueAndStatus(Long venueId, Token.TokenStatus status) {
        return tokenRepository.countByVenueIdAndStatus(venueId, status);
    }
    
    public long getTokensCountByUserAndStatus(Long userId, Token.TokenStatus status) {
        return tokenRepository.countByUserIdAndStatus(userId, status);
    }
    
    /**
     * Check if user has active token
     */
    public boolean hasActiveToken(Long userId, Long venueId, LocalDate date) {
        return tokenRepository.hasActiveToken(userId, venueId, date);
    }
}
