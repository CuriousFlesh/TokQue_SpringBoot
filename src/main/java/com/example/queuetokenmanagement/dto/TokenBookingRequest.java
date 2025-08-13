package com.example.queuetokenmanagement.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for Token Booking Request
 * 
 * This class represents the data structure for token booking requests.
 * It includes validation annotations to ensure data integrity.
 */
public class TokenBookingRequest {
    
    @NotNull(message = "Venue ID is required")
    private Long venueId;
    
    @NotNull(message = "Booking date is required")
    private LocalDate bookingDate;
    
    @NotNull(message = "Booking time is required")
    private LocalTime bookingTime;
    
    private String notes;
    
    // Constructors
    public TokenBookingRequest() {}
    
    public TokenBookingRequest(Long venueId, LocalDate bookingDate, LocalTime bookingTime) {
        this.venueId = venueId;
        this.bookingDate = bookingDate;
        this.bookingTime = bookingTime;
    }
    
    // Getters and Setters
    public Long getVenueId() {
        return venueId;
    }
    
    public void setVenueId(Long venueId) {
        this.venueId = venueId;
    }
    
    public LocalDate getBookingDate() {
        return bookingDate;
    }
    
    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }
    
    public LocalTime getBookingTime() {
        return bookingTime;
    }
    
    public void setBookingTime(LocalTime bookingTime) {
        this.bookingTime = bookingTime;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
}
