package com.SLIIT.apartment_sales_system.controller;

import com.SLIIT.apartment_sales_system.modal.User;
import com.SLIIT.apartment_sales_system.payload.LoginRequest;
import com.SLIIT.apartment_sales_system.payload.UserUpdateDTO;
import com.SLIIT.apartment_sales_system.service.CustomUserDetailsService;
import com.SLIIT.apartment_sales_system.service.UserService;
import com.SLIIT.apartment_sales_system.util.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

@RestController // Marks this class as a REST controller
@RequestMapping("/api/auth") // Base URL for all endpoints in this controller
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    public AuthController(UserService userService, AuthenticationManager authenticationManager, JwtUtil jwtUtil, CustomUserDetailsService userDetailsService) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }


    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        try {
            // Business logic is handled by the service layer
            User registeredUser = userService.registerNewUser(user);
            // Return the created user with a 201 Created status
            return new ResponseEntity<>(registeredUser, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            // Return a 400 Bad Request if the email is already in use
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
    // Login Endpoint
    @PostMapping("/login")
    public ResponseEntity<?> createAuthenticationToken(@RequestBody LoginRequest loginRequest) throws Exception {
        try {
            // 1. Authenticate the user using Spring's AuthenticationManager
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );
        } catch (Exception e) {
            return new ResponseEntity<>("Invalid username or password.", HttpStatus.UNAUTHORIZED);
        }

        // 2. Load the full UserDetails object
        final UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getEmail());

        // 3. Generate the JWT token
        final String jwt = jwtUtil.generateToken(userDetails);

        // 4. Return the token to the client
        return ResponseEntity.ok(Collections.singletonMap("token", jwt));
    }
    // 1. Get Current User Profile (Read operation)
    @GetMapping("/profile")
    public ResponseEntity<User> getUserProfile(Authentication authentication) {
        // We use the email from the JWT to find the user
        User user = userService.findUserByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User profile not found."));
        return ResponseEntity.ok(user);
    }

    // 2. Update Current User Profile (Update operation)
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody UserUpdateDTO updateDTO, Authentication authentication) {
        try {
            User updatedUser = userService.updateUserDetails(authentication.getName(), updateDTO);
            return ResponseEntity.ok(updatedUser);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // 3. Delete Current User Profile (Delete operation)
    @DeleteMapping("/profile")
    public ResponseEntity<String> deleteProfile(Authentication authentication) {
        userService.deleteUserAccount(authentication.getName());
        return ResponseEntity.ok("Your account has been successfully deleted.");
    }
}
