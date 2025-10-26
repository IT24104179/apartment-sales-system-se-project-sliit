package com.SLIIT.apartment_sales_system.controller;

import com.SLIIT.apartment_sales_system.modal.Property;
import com.SLIIT.apartment_sales_system.modal.PropertyStatus;
import com.SLIIT.apartment_sales_system.modal.User;
import com.SLIIT.apartment_sales_system.payload.PropertyResponse;
import com.SLIIT.apartment_sales_system.service.PropertyService;
import com.SLIIT.apartment_sales_system.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
// Note: Security check is handled in SecurityConfig.java for the entire path
public class AdminController {

    private final UserService userService;
    private final PropertyService propertyService;

    public AdminController(UserService userService, PropertyService propertyService) {
        this.userService = userService;
        this.propertyService = propertyService;
    }

    // --- User Management ---

    // 1. Get all users
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        // Note: For security, a DTO should be used to filter out sensitive data like HASHED passwords
        // For this project, we return the entity but exclude password serialization (often done with @JsonIgnore in User entity)
        return ResponseEntity.ok(userService.findAllUsers());
    }

    // 2. Delete a user by ID
    @DeleteMapping("/users/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("User with ID " + id + " deleted successfully.");
    }

    // --- Property Management ---

    // 3. Get all listings (including PENDING_VERIFICATION, SOLD, etc.)
    @GetMapping("/properties/all")
    public ResponseEntity<List<PropertyResponse>> getAllPropertiesForReview() {
        return ResponseEntity.ok(propertyService.findAllPropertiesAsResponse());
    }

    // 4. Approve/Reject a listing (Change status)
    @PutMapping("/properties/{id}/status")
    public ResponseEntity<?> updatePropertyStatus(@PathVariable Long id, @RequestBody PropertyStatus status) {
        try {
            Property updatedProperty = propertyService.updatePropertyStatus(id, status);
            return ResponseEntity.ok(updatedProperty);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }
}