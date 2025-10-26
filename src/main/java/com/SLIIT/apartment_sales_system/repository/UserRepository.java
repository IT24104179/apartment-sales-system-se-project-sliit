package com.SLIIT.apartment_sales_system.repository;

import com.SLIIT.apartment_sales_system.modal.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// JpaRepository gives us basic methods like save(), findById(), findAll(), etc.
public interface UserRepository extends JpaRepository<User, Long> {

    // Custom method: Spring Data JPA automatically generates the SQL query
    // based on the method name.
    Optional<User> findByEmail(String email);
}