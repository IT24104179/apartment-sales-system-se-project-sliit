package com.SLIIT.apartment_sales_system.repository;

import com.SLIIT.apartment_sales_system.modal.Property;
import com.SLIIT.apartment_sales_system.modal.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface PropertyRepository extends JpaRepository<Property, Long>, JpaSpecificationExecutor<Property> {
    // We'll add custom search/filter methods here later
    // No custom methods needed here, the Specification will handle the filtering
    
    // Find all properties by a specific user (for sellers/agents to see their own listings)
    List<Property> findByListedBy(User user);
}