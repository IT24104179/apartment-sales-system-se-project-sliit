package com.SLIIT.apartment_sales_system.service;

import com.SLIIT.apartment_sales_system.modal.Property;
import com.SLIIT.apartment_sales_system.modal.PropertyStatus;
import com.SLIIT.apartment_sales_system.modal.Role;
import com.SLIIT.apartment_sales_system.modal.User;
import com.SLIIT.apartment_sales_system.payload.PropertyResponse;
import com.SLIIT.apartment_sales_system.payload.PropertySearchCriteria;
import com.SLIIT.apartment_sales_system.repository.BookingRepository;
import com.SLIIT.apartment_sales_system.repository.PropertyRepository;
import com.SLIIT.apartment_sales_system.specification.PropertySpecification;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PropertyService {

    public final PropertyRepository propertyRepository;
    private final UserService userService; // We'll need a method to fetch the user
    private final PropertySpecification propertySpecification;
    private final BookingRepository bookingRepository;

    public PropertyService(PropertyRepository propertyRepository, UserService userService, PropertySpecification propertySpecification, BookingRepository bookingRepository) {
        this.propertyRepository = propertyRepository;
        this.userService = userService;
        this.propertySpecification = propertySpecification;
        this.bookingRepository = bookingRepository;
    }

    public Property createListing(Property property, String userEmail) {
        // 1. Fetch the User object based on the email from the JWT
        Optional<User> userOptional = userService.findUserByEmail(userEmail);

        if (userOptional.isEmpty()) {
            throw new UsernameNotFoundException("Listing failed. User not found.");
        }

        User listingUser = userOptional.get();

        // 2. Security Check: Only Seller or Agent roles are allowed to create listings
        if (listingUser.getRole() != Role.SELLER && listingUser.getRole() != Role.AGENT) {
            throw new SecurityException("Only Sellers or Agents can create property listings.");
        }

        // 3. Set the 'listedBy' field and save
        property.setListedBy(listingUser);
        return propertyRepository.save(property);
    }

    // New method for fetching a single listing
    public Optional<Property> getListingById(Long id) {
        return propertyRepository.findById(id);
    }

    // You will add update and delete methods here later.
    // NEW METHOD: Filtering and Searching
    public List<PropertyResponse> searchProperties(PropertySearchCriteria criteria) {
        Specification<Property> spec = propertySpecification.filterByCriteria(criteria);

        // 1. Fetch the list of entities
        List<Property> entities = propertyRepository.findAll(spec);

        // 2. Map entities to DTOs using the stream API
        return entities.stream()
                .map(PropertyResponse::fromEntity)
                .collect(Collectors.toList());
    }
    // 1. Find all properties (for Admin review)
    public List<Property> findAllProperties() {
        return propertyRepository.findAll();
    }

    // 2. Update status (for Admin approval)
    @Transactional
    public Property updatePropertyStatus(Long id, PropertyStatus newStatus) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Property not found with ID: " + id));

        property.setStatus(newStatus);
        return propertyRepository.save(property);
    }

    // NOTE: You must also update getListingById (e.g., return PropertyResponse or just keep it as Optional<Property> and use mapping in controller)
    // For simplicity, let's update getListingById to return the DTO as well.
    public Optional<PropertyResponse> getListingByIdAsResponse(Long id) {
        return propertyRepository.findById(id)
                .map(PropertyResponse::fromEntity); // Map the found entity to the DTO
    }

    // NEW: Update an existing listing
    public Property updateListing(Long propertyId, Property updatedProperty, String userEmail) {
        Property existingProperty = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Property not found."));

        User listingUser = userService.findUserByEmail(userEmail)
                .orElseThrow(() -> new SecurityException("User not found."));

        // SECURITY CHECK: Must be the owner to update the listing
        if (!existingProperty.getListedBy().getId().equals(listingUser.getId())) {
            throw new SecurityException("You are not authorized to update this listing.");
        }

        // Apply mutable fields from the updatedProperty object
        existingProperty.setTitle(updatedProperty.getTitle());
        existingProperty.setDescription(updatedProperty.getDescription());
        existingProperty.setPrice(updatedProperty.getPrice());
        existingProperty.setLocationAddress(updatedProperty.getLocationAddress());
        existingProperty.setBedrooms(updatedProperty.getBedrooms());
        existingProperty.setBathrooms(updatedProperty.getBathrooms());
        existingProperty.setSquareFootage(updatedProperty.getSquareFootage());
        existingProperty.setMainImageUrl(updatedProperty.getMainImageUrl());
        existingProperty.setImageUrls(updatedProperty.getImageUrls());

        // Status can be updated via a dedicated Admin/Agent endpoint, but for simplicity, we allow the owner to change it too.
        existingProperty.setStatus(updatedProperty.getStatus());

        return propertyRepository.save(existingProperty);
    }

    // NEW: Delete a listing
    public void deleteListing(Long propertyId, String userEmail) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Property not found."));

        User listingUser = userService.findUserByEmail(userEmail)
                .orElseThrow(() -> new SecurityException("User not found."));

        // SECURITY CHECK: Must be the owner to delete the listing
        if (!property.getListedBy().getId().equals(listingUser.getId())) {
            throw new SecurityException("You are not authorized to delete this listing.");
        }

        // Delete all bookings associated with this property first
        bookingRepository.deleteAll(bookingRepository.findByProperty_Id(propertyId));
        
        // Now delete the property
        propertyRepository.delete(property);
    }

    // NEW: Get properties by user email (for sellers/agents to see their own listings)
    public List<PropertyResponse> getPropertiesByUserEmail(String userEmail) {
        User user = userService.findUserByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found."));

        List<Property> userProperties = propertyRepository.findByListedBy(user);

        return userProperties.stream()
                .map(PropertyResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // NEW: Get all properties as PropertyResponse (for admin panel)
    public List<PropertyResponse> findAllPropertiesAsResponse() {
        List<Property> properties = propertyRepository.findAll();
        return properties.stream()
                .map(PropertyResponse::fromEntity)
                .collect(Collectors.toList());
    }
}