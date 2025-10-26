package com.SLIIT.apartment_sales_system.filter;

import com.SLIIT.apartment_sales_system.service.CustomUserDetailsService;
import com.SLIIT.apartment_sales_system.util.JwtUtil;
import io.jsonwebtoken.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    public JwtRequestFilter(CustomUserDetailsService userDetailsService, JwtUtil jwtUtil) {
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException, java.io.IOException {

        final String authorizationHeader = request.getHeader("Authorization");

        String username = null;
        String jwt = null;

        // 1. Extract the Token from the Header
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7); // Remove "Bearer "
            try {
                username = jwtUtil.extractUsername(jwt);
                System.out.println("DEBUG: Extracted username from JWT: " + username);
            } catch (Exception e) {
                System.out.println("DEBUG: JWT token extraction failed: " + e.getMessage());
                // Log error: token is malformed or expired
            }
        } else {
            System.out.println("DEBUG: No valid Authorization header found. Header: " + authorizationHeader);
        }

        // 2. Validate the Token and User
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            System.out.println("DEBUG: Attempting to load user details for: " + username);
            try {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
                System.out.println("DEBUG: User details loaded successfully for: " + username);

                if (jwtUtil.validateToken(jwt, userDetails)) {
                    System.out.println("DEBUG: JWT token validation successful for: " + username);
                    // 3. Create Authentication Token
                    UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                    // Set authentication details (like IP address)
                    usernamePasswordAuthenticationToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request));

                    // 4. Set the security context (User is now considered logged in for this request)
                    SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                    System.out.println("DEBUG: Authentication context set successfully for: " + username);
                } else {
                    System.out.println("DEBUG: JWT token validation failed for: " + username);
                }
            } catch (Exception e) {
                System.out.println("DEBUG: Failed to load user details for: " + username + ", Error: " + e.getMessage());
            }
        } else {
            System.out.println("DEBUG: Skipping authentication - username: " + username + ", existing auth: " + 
                (SecurityContextHolder.getContext().getAuthentication() != null));
        }

        // Continue the filter chain
        chain.doFilter(request, response);
    }
}
