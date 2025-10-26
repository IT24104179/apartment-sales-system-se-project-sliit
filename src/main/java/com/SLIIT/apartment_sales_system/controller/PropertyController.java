package com.SLIIT.apartment_sales_system.controller;

import com.SLIIT.apartment_sales_system.modal.Property;
import com.SLIIT.apartment_sales_system.payload.PropertyResponse;
import com.SLIIT.apartment_sales_system.payload.PropertySearchCriteria;
import com.SLIIT.apartment_sales_system.service.PropertyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/properties")
public class PropertyController {

    private final PropertyService propertyService;

    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    // 1. Create Property Listing (Secured by JWT Filter)
    @PostMapping
    public ResponseEntity<?> createListing(@Valid @RequestBody Property property, Authentication authentication) {
        // The 'Authentication' object is automatically populated by the JWT Filter
        String userEmail = authentication.getName();

        try {
            Property newListing = propertyService.createListing(property, userEmail);
            return new ResponseEntity<>(newListing, HttpStatus.CREATED);
        } catch (SecurityException e) {
            // Catches "Only Sellers or Agents can create property listings."
            return new ResponseEntity<>(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to create listing: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // 2. Get Single Property Listing (Public access for buyers)
    @GetMapping("/{id}")
    public ResponseEntity<PropertyResponse> getListing(@PathVariable Long id) {
        Optional<PropertyResponse> property = propertyService.getListingByIdAsResponse(id); // Use new DTO method
        return property.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
    // 3. SEARCH AND FILTER Endpoint (Public) - Updated to return list of DTOs
    @PostMapping("/search")
    public ResponseEntity<List<PropertyResponse>> searchListings(@RequestBody PropertySearchCriteria criteria) {
        List<PropertyResponse> listings = propertyService.searchProperties(criteria); // Uses the new DTO method
        return ResponseEntity.ok(listings);
    }

//    // 3. Get All Property Listings (Public access for buyers)
//    @GetMapping
//    public ResponseEntity<List<Property>> getAllListings() {
//        // Simple findAll for now, will be updated with search/filter next
//        List<Property> listings = propertyService.propertyRepository.findAll();
//        return ResponseEntity.ok(listings);
//    }

    // ... Update and Delete endpoints will be added later ...
    // 4. Update Property Listing (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateListing(@PathVariable Long id,
                                           @Valid @RequestBody Property property,
                                           Authentication authentication) {
        try {
            Property updatedListing = propertyService.updateListing(id, property, authentication.getName());
            return ResponseEntity.ok(updatedListing);
        } catch (SecurityException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.FORBIDDEN); // 403
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND); // 404
        }
    }

    // 5. Delete Property Listing (DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteListing(@PathVariable Long id, Authentication authentication) {
        try {
            propertyService.deleteListing(id, authentication.getName());
            return ResponseEntity.ok("Property with ID " + id + " deleted successfully.");
        } catch (SecurityException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.FORBIDDEN); // 403
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND); // 404
        }
    }

    // 6. Get My Properties (for sellers/agents to see their own listings)
    @GetMapping("/my-properties")
    public ResponseEntity<List<PropertyResponse>> getMyProperties(Authentication authentication) {
        String userEmail = authentication.getName();
        List<PropertyResponse> myProperties = propertyService.getPropertiesByUserEmail(userEmail);
        return ResponseEntity.ok(myProperties);
    }
}