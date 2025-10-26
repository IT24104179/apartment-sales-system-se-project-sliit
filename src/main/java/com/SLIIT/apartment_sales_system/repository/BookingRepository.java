package com.SLIIT.apartment_sales_system.repository;

import com.SLIIT.apartment_sales_system.modal.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Find all bookings for a specific buyer
    List<Booking> findByBuyerId(Long buyerId);

    // Find all bookings related to a property (viewable by the agent/seller)
    @Query("SELECT b FROM Booking b WHERE b.property.listedBy.id = :userId")
    List<Booking> findByPropertyListedBy_Id(@Param("userId") Long agentOrSellerId);
    
    // Find all bookings for a specific property
    List<Booking> findByProperty_Id(Long propertyId);
}
