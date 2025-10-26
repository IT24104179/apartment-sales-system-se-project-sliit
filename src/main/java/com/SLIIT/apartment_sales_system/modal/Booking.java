package com.SLIIT.apartment_sales_system.modal;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The Buyer who requested the viewing
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    // The Property being viewed
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @Column(nullable = false)
    private LocalDateTime requestedTime; // The time the buyer wants to view

    @Column
    private LocalDateTime confirmedTime; // The final agreed time (can be different from requestedTime)

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private BookingStatus status = BookingStatus.PENDING; // Default status

    private LocalDateTime bookingDate = LocalDateTime.now(); // When the request was made

    private String notes; // Any notes from the buyer or agent
}
