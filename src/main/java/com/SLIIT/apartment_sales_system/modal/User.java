package com.SLIIT.apartment_sales_system.modal;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity // Marks this class as a JPA entity (maps to a database table)
@Table(name = "users") // Specifies the name of the database table
@Data // From Lombok: automatically generates getters, setters, toString, equals, and hashCode
@NoArgsConstructor // From Lombok: automatically generates a constructor with no arguments
@AllArgsConstructor // From Lombok: automatically generates a constructor with all arguments

public class User {
    @Id // Specifies the primary key of the entity
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Database will auto-generate this ID
    private Long id;

    @Column(unique = true, nullable = false) // Ensures email is unique and cannot be null
    private String email;

    @Column(nullable = false)
    private String password; // Will store the HASHED password

    @Column(nullable = false)
    private String fullName;

    // We need a way to distinguish between Buyers, Sellers, Agents, and Admins
    @Enumerated(EnumType.STRING) // Stores the enum name (e.g., "BUYER") as a string in the DB
    @Column(nullable = false)
    private Role role; // We'll define the Role enum next
}
