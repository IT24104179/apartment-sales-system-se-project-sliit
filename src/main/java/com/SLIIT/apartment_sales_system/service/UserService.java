package com.SLIIT.apartment_sales_system.service;

import com.SLIIT.apartment_sales_system.modal.User;
import com.SLIIT.apartment_sales_system.payload.UserUpdateDTO;
import com.SLIIT.apartment_sales_system.repository.BookingRepository;
import com.SLIIT.apartment_sales_system.repository.PropertyRepository;
import com.SLIIT.apartment_sales_system.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service // Marks this class as a Service component

public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BookingRepository bookingRepository;
    private final PropertyRepository propertyRepository;

    // Constructor Injection: Spring automatically provides the required dependencies
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, 
                      BookingRepository bookingRepository, PropertyRepository propertyRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.bookingRepository = bookingRepository;
        this.propertyRepository = propertyRepository;
    }

    public User registerNewUser(User user) {
        // 1. Check if a user with this email already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email address is already in use.");
        }

        // 2. Hash the plain-text password for security
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);

        // 3. Save the new user to the database
        return userRepository.save(user);
    }
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        
        // 1. Delete all bookings where this user is the buyer
        bookingRepository.deleteAll(bookingRepository.findByBuyerId(user.getId()));
        
        // 2. Delete all bookings for properties owned by this user
        bookingRepository.deleteAll(bookingRepository.findByPropertyListedBy_Id(user.getId()));
        
        // 3. Delete all properties owned by this user
        propertyRepository.deleteAll(propertyRepository.findByListedBy(user));
        
        // 4. Finally, delete the user
        userRepository.deleteById(id);
    }

    // You will add a login method here later
    public Optional<User> findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User updateUserDetails(String currentEmail, UserUpdateDTO updateDTO) {
        // 1. Find the current user by the email in the JWT
        User user = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found."));

        // 2. Validate new email uniqueness (if changing)
        if (!updateDTO.getEmail().equals(currentEmail)) {
            if (userRepository.findByEmail(updateDTO.getEmail()).isPresent()) {
                throw new IllegalArgumentException("New email is already in use.");
            }
            user.setEmail(updateDTO.getEmail());
        }

        // 3. Apply changes
        user.setFullName(updateDTO.getFullName());

        // 4. Save and return
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUserAccount(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        // 1. Delete all bookings where this user is the buyer
        bookingRepository.deleteAll(bookingRepository.findByBuyerId(user.getId()));
        
        // 2. Delete all bookings for properties owned by this user
        bookingRepository.deleteAll(bookingRepository.findByPropertyListedBy_Id(user.getId()));
        
        // 3. Delete all properties owned by this user
        propertyRepository.deleteAll(propertyRepository.findByListedBy(user));
        
        // 4. Finally, delete the user
        userRepository.delete(user);
    }
}
