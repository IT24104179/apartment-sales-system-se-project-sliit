package com.SLIIT.apartment_sales_system.controller;

import com.SLIIT.apartment_sales_system.dto.BookingResponse;
import com.SLIIT.apartment_sales_system.modal.BookingStatus;
import com.SLIIT.apartment_sales_system.service.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // DTO for Booking Request (for clean input)
    private record BookingRequest(Long propertyId, LocalDateTime requestedTime, String notes) {}

    // 1. Buyer: Request a Viewing Appointment (Secured for ALL logged-in users)
    @PostMapping
    public ResponseEntity<?> requestBooking(@RequestBody BookingRequest request, Authentication authentication) {
        System.out.println("DEBUG: BookingController.requestBooking called");
        System.out.println("DEBUG: Authentication object: " + authentication);
        System.out.println("DEBUG: Authentication name: " + (authentication != null ? authentication.getName() : "null"));
        System.out.println("DEBUG: Authentication authorities: " + (authentication != null ? authentication.getAuthorities() : "null"));
        
        try {
            String buyerEmail = authentication.getName();
            System.out.println("DEBUG: Buyer email extracted: " + buyerEmail);
            BookingResponse newBooking = bookingService.requestViewingAsResponse(request.propertyId(), request.requestedTime(), request.notes(), buyerEmail);
            return new ResponseEntity<>(newBooking, HttpStatus.CREATED);
        } catch (Exception e) {
            System.out.println("DEBUG: Exception in requestBooking: " + e.getMessage());
            e.printStackTrace();
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // Test endpoint to debug authentication
    @GetMapping("/test-auth")
    public ResponseEntity<?> testAuthentication(Authentication authentication) {
        System.out.println("DEBUG: Test auth endpoint called");
        System.out.println("DEBUG: Authentication: " + authentication);
        if (authentication != null) {
            return ResponseEntity.ok(Map.of(
                "authenticated", true,
                "username", authentication.getName(),
                "authorities", authentication.getAuthorities().toString()
            ));
        } else {
            return ResponseEntity.ok(Map.of("authenticated", false));
        }
    }

    // 2. Buyer: View their own bookings
    @GetMapping("/my")
    public ResponseEntity<List<BookingResponse>> getMyBookings(Authentication authentication) {
        return ResponseEntity.ok(bookingService.getBookingResponsesByBuyerEmail(authentication.getName()));
    }

    // 3. Agent/Seller: View bookings for their properties
    @GetMapping("/property-bookings")
    public ResponseEntity<List<BookingResponse>> getBookingsForMyProperties(Authentication authentication) {
        return ResponseEntity.ok(bookingService.getBookingResponsesByAgentOrSellerEmail(authentication.getName()));
    }

    // 4. Agent/Seller: Update Booking Status/Time
    // Input DTO for Status Update
    private record StatusUpdateRequest(BookingStatus status, LocalDateTime confirmedTime) {}

    @PutMapping("/{bookingId}")
    public ResponseEntity<?> updateBooking(@PathVariable Long bookingId,
                                           @RequestBody StatusUpdateRequest request,
                                           Authentication authentication) {
        try {
            BookingResponse updatedBooking = bookingService.updateBookingStatusAsResponse(
                    bookingId,
                    request.status(),
                    request.confirmedTime(),
                    authentication.getName()
            );
            return ResponseEntity.ok(updatedBooking);
        } catch (SecurityException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.FORBIDDEN); // 403
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND); // 404
        }
    }
}