package com.example.queuetokenmanagement.config;

import com.example.queuetokenmanagement.model.User;
import com.example.queuetokenmanagement.model.Venue;
import com.example.queuetokenmanagement.service.UserService;
import com.example.queuetokenmanagement.service.VenueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Data Initializer - Seeds the database with test data
 * 
 * This component runs on application startup to create initial test data
 * for development and testing purposes.
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private VenueService venueService;
    
    @Override
    public void run(String... args) throws Exception {
        // Only initialize data if no users exist
        if (userService.getTotalUsers() == 0) {
            initializeTestData();
        }
    }
    
    private void initializeTestData() {
        System.out.println("🚀 Initializing test data...");
        
        // Create Root Admin
        User rootAdmin = new User();
        rootAdmin.setUsername("admin");
        rootAdmin.setEmail("admin@queuesystem.com");
        rootAdmin.setPassword("admin123");
        rootAdmin.setFullName("System Administrator");
        rootAdmin.setRole(User.UserRole.ROOT_ADMIN);
        rootAdmin.setPhoneNumber("+1234567890");
        userService.registerUser(rootAdmin);
        System.out.println("✅ Created Root Admin: admin/admin123");
        
        // Create Venue Admin
        User venueAdmin = new User();
        venueAdmin.setUsername("venue_admin");
        venueAdmin.setEmail("venue@clinic.com");
        venueAdmin.setPassword("venue123");
        venueAdmin.setFullName("Clinic Manager");
        venueAdmin.setRole(User.UserRole.VENUE_ADMIN);
        venueAdmin.setPhoneNumber("+1234567891");
        userService.registerUser(venueAdmin);
        System.out.println("✅ Created Venue Admin: venue_admin/venue123");
        
        // Create End User
        User endUser = new User();
        endUser.setUsername("customer");
        endUser.setEmail("customer@example.com");
        endUser.setPassword("customer123");
        endUser.setFullName("John Customer");
        endUser.setRole(User.UserRole.END_USER);
        endUser.setPhoneNumber("+1234567892");
        userService.registerUser(endUser);
        System.out.println("✅ Created End User: customer/customer123");
        
        // Create Venue
        Venue clinic = new Venue();
        clinic.setVenueName("City Medical Clinic");
        clinic.setDescription("A modern medical clinic providing comprehensive healthcare services");
        clinic.setAddress("123 Main Street, Downtown, City");
        clinic.setPhoneNumber("+1234567893");
        clinic.setEmail("info@cityclinic.com");
        clinic.setCapacity(50);
        clinic.setOperatingHours("Monday-Friday: 8:00 AM - 6:00 PM, Saturday: 9:00 AM - 2:00 PM");
        clinic.setVenueAdmin(venueAdmin);
        venueService.registerVenue(clinic);
        System.out.println("✅ Created Venue: City Medical Clinic");
        
        // Create another Venue Admin and Venue
        User bankAdmin = new User();
        bankAdmin.setUsername("bank_admin");
        bankAdmin.setEmail("admin@citybank.com");
        bankAdmin.setPassword("bank123");
        bankAdmin.setFullName("Bank Manager");
        bankAdmin.setRole(User.UserRole.VENUE_ADMIN);
        bankAdmin.setPhoneNumber("+1234567894");
        userService.registerUser(bankAdmin);
        System.out.println("✅ Created Bank Admin: bank_admin/bank123");
        
        Venue bank = new Venue();
        bank.setVenueName("City Bank Branch");
        bank.setDescription("Full-service banking branch with teller services and loan processing");
        bank.setAddress("456 Oak Avenue, Financial District, City");
        bank.setPhoneNumber("+1234567895");
        bank.setEmail("service@citybank.com");
        bank.setCapacity(30);
        bank.setOperatingHours("Monday-Friday: 9:00 AM - 5:00 PM, Saturday: 9:00 AM - 1:00 PM");
        bank.setVenueAdmin(bankAdmin);
        venueService.registerVenue(bank);
        System.out.println("✅ Created Venue: City Bank Branch");
        
        // Approve venues (simulating root admin approval)
        try {
            venueService.approveVenue(clinic.getId(), rootAdmin, "Approved - Valid medical facility");
            venueService.approveVenue(bank.getId(), rootAdmin, "Approved - Licensed banking institution");
            System.out.println("✅ Approved both venues");
        } catch (Exception e) {
            System.out.println("⚠️ Could not approve venues: " + e.getMessage());
        }
        
        System.out.println("🎉 Test data initialization completed!");
        System.out.println("\n📋 Test Accounts:");
        System.out.println("  Root Admin: admin / admin123");
        System.out.println("  Venue Admin: venue_admin / venue123");
        System.out.println("  End User: customer / customer123");
        System.out.println("  Bank Admin: bank_admin / bank123");
        System.out.println("\n🌐 Application is ready at: http://localhost:8080");
    }
}
