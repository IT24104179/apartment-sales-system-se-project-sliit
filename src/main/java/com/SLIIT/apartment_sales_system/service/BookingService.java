package com.SLIIT.apartment_sales_system.service;

import com.SLIIT.apartment_sales_system.dto.BookingResponse;
import com.SLIIT.apartment_sales_system.modal.Booking;
import com.SLIIT.apartment_sales_system.modal.BookingStatus;
import com.SLIIT.apartment_sales_system.modal.Property;
import com.SLIIT.apartment_sales_system.modal.Role;
import com.SLIIT.apartment_sales_system.modal.User;
import com.SLIIT.apartment_sales_system.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserService userService;
    private final PropertyService propertyService; // To find the property
    private final EmailService emailService;

    public BookingService(BookingRepository bookingRepository, UserService userService, PropertyService propertyService, EmailService emailService) {
        this.bookingRepository = bookingRepository;
        this.userService = userService;
        this.propertyService = propertyService;
        this.emailService = emailService;
    }

    // 1. BUYER ACTION: Request a new viewing
    public Booking requestViewing(Long propertyId, LocalDateTime requestedTime, String notes, String buyerEmail) {

        // Ensure property exists
        Optional<Property> propertyOptional = propertyService.getListingById(propertyId);
        if (propertyOptional.isEmpty()) {
            throw new IllegalArgumentException("Property not found.");
        }
        Property property = propertyOptional.get();

        // Get the Buyer User
        Optional<User> buyerOptional = userService.findUserByEmail(buyerEmail);
        if (buyerOptional.isEmpty()) {
            throw new SecurityException("Buyer not logged in or user not found.");
        }
        User buyer = buyerOptional.get();
        
        // ROLE VALIDATION: Only BUYER can request viewings
        if (buyer.getRole() != Role.BUYER) {
            throw new SecurityException("Only buyers can request property viewings. Your role: " + buyer.getRole());
        }
        
        User agentOrSeller = property.getListedBy(); // The recipient

        // 1. Create and save the booking
        Booking booking = new Booking();
        booking.setBuyer(buyer);
        booking.setProperty(property);
        booking.setRequestedTime(requestedTime);
        booking.setStatus(BookingStatus.PENDING);
        booking.setConfirmedTime(requestedTime);
        booking.setNotes(notes);

        Booking savedBooking = bookingRepository.save(booking);

        // 2. --- NEW: Send Email Notification to Agent/Seller ---
        String subject = "New Viewing Request for " + property.getTitle();
        String notesSection = (notes != null && !notes.trim().isEmpty()) 
                ? "\n\nBuyer's Notes: " + notes 
                : "";
        String body = String.format(
                "Hello %s,\n\nA new viewing has been requested for your property: %s (ID: %d).\n" +
                        "Requested Time: %s\nBuyer: %s (%s)%s\n\nPlease log in to the platform to confirm or reschedule the booking.",
                agentOrSeller.getFullName(),
                property.getTitle(),
                property.getId(),
                requestedTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), // Formats date nicely
                buyer.getFullName(),
                buyer.getEmail(),
                notesSection
        );
        emailService.sendEmail(agentOrSeller.getEmail(), subject, body);
        // --------------------------------------------------------

        return savedBooking;
    }

    // 2. AGENT/SELLER ACTION: Change the booking status or time
    public Booking updateBookingStatus(Long bookingId, BookingStatus newStatus, LocalDateTime newTime, String agentOrSellerEmail) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found."));

        // Get the user performing the action (Agent/Seller)
        User actionUser = userService.findUserByEmail(agentOrSellerEmail)
                .orElseThrow(() -> new SecurityException("User not found."));

        // SECURITY CHECK: Ensure the user owns the listing
        if (!booking.getProperty().getListedBy().getId().equals(actionUser.getId())) {
            throw new SecurityException("You are not authorized to manage this booking.");
        }

        // Handle Status Change Logic
        booking.setStatus(newStatus);

        if (newTime != null) {
            booking.setConfirmedTime(newTime);
            // If they propose a new time, the status might implicitly change
            if (newStatus == BookingStatus.PENDING) {
                booking.setStatus(BookingStatus.RESCHEDULED);
            }
        }

        return bookingRepository.save(booking);
    }

    // 3. Buyer gets their bookings
    public List<Booking> getBookingsByBuyerEmail(String buyerEmail) {
        User buyer = userService.findUserByEmail(buyerEmail)
                .orElseThrow(() -> new SecurityException("User not found."));
        return bookingRepository.findByBuyerId(buyer.getId());
    }

    // 4. Agent/Seller gets their property's bookings
    public List<Booking> getBookingsByAgentOrSellerEmail(String email) {
        User agentOrSeller = userService.findUserByEmail(email)
                .orElseThrow(() -> new SecurityException("User not found."));
        // This relies on the custom repository method we defined
        return bookingRepository.findByPropertyListedBy_Id(agentOrSeller.getId());
    }

    // Helper method to convert Booking entity to BookingResponse DTO
    public BookingResponse convertToBookingResponse(Booking booking) {
        return new BookingResponse(
            booking.getId(),
            booking.getProperty().getId(),
            booking.getProperty().getTitle(),
            booking.getProperty().getLocationAddress(),
            booking.getBuyer().getEmail(),
            booking.getBuyer().getFullName(),
            booking.getRequestedTime(),
            booking.getConfirmedTime(),
            booking.getStatus(),
            booking.getNotes()
        );
    }

    // 5. Buyer gets their bookings as DTOs
    public List<BookingResponse> getBookingResponsesByBuyerEmail(String buyerEmail) {
        List<Booking> bookings = getBookingsByBuyerEmail(buyerEmail);
        return bookings.stream()
                .map(this::convertToBookingResponse)
                .collect(Collectors.toList());
    }

    // 6. Agent/Seller gets their property's bookings as DTOs
    public List<BookingResponse> getBookingResponsesByAgentOrSellerEmail(String email) {
        List<Booking> bookings = getBookingsByAgentOrSellerEmail(email);
        return bookings.stream()
                .map(this::convertToBookingResponse)
                .collect(Collectors.toList());
    }

    // 7. Create booking and return as DTO
    public BookingResponse requestViewingAsResponse(Long propertyId, LocalDateTime requestedTime, String notes, String buyerEmail) {
        Booking booking = requestViewing(propertyId, requestedTime, notes, buyerEmail);
        return convertToBookingResponse(booking);
    }

    // 8. Update booking and return as DTO
    public BookingResponse updateBookingStatusAsResponse(Long bookingId, BookingStatus newStatus, LocalDateTime newTime, String agentOrSellerEmail) {
        Booking booking = updateBookingStatus(bookingId, newStatus, newTime, agentOrSellerEmail);
        return convertToBookingResponse(booking);
    }
}