package com.SLIIT.apartment_sales_system.modal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "properties")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT") // TEXT is good for long descriptions
    private String description;

    @Column(nullable = false)
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than zero")
    private BigDecimal price; // Use BigDecimal for currency for precision

    @Column(nullable = false)
    private String locationAddress; // e.g., "123 Main St, Colombo 7"

    @Column(nullable = false)
    private int bedrooms;

    @Column(nullable = false)
    private int bathrooms;

    @Column(nullable = false)
    private double squareFootage;

    // Use a simple string array (or separate table later) for image URLs
    // For now, let's keep it simple: assume one main image path
    private String mainImageUrl;

    // Store multiple image URLs as a JSON array (up to 8 images)
    @ElementCollection
    @CollectionTable(name = "property_images", joinColumns = @JoinColumn(name = "property_id"))
    @Column(name = "image_url", length = 500)
    private List<String> imageUrls = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PropertyStatus status = PropertyStatus.AVAILABLE; // Default status

    @Column(updatable = false)
    private LocalDateTime datePosted = LocalDateTime.now();

    // Link the property back to the user (Seller or Agent) who posted it
    @ManyToOne(fetch = FetchType.LAZY) // Many properties to one user
    @JoinColumn(name = "user_id", nullable = false) // Foreign key column name
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) // Fix Hibernate lazy loading serialization
    private User listedBy;
}
