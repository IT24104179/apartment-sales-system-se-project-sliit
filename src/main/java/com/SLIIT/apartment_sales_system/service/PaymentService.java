package com.SLIIT.apartment_sales_system.service;

import com.SLIIT.apartment_sales_system.modal.Property;
import com.SLIIT.apartment_sales_system.modal.PropertyStatus;
import com.SLIIT.apartment_sales_system.modal.User;
import com.SLIIT.apartment_sales_system.payload.PaymentRequest;
import com.SLIIT.apartment_sales_system.repository.PropertyRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import com.SLIIT.apartment_sales_system.strategy.PricingContext;
import java.math.RoundingMode;

@Service
public class PaymentService {

    private final PropertyRepository propertyRepository;
    private final PropertyService propertyService;
    private final UserService userService;
    private final EmailService  emailService;

    public PaymentService(PropertyRepository propertyRepository, PropertyService propertyService, CustomUserDetailsService userService, UserService userService1, EmailService emailService) {
        this.propertyRepository = propertyRepository;
        this.propertyService = propertyService;
        this.userService = userService1;
        this.emailService = emailService;
    }

    /**
     * Handles the mock payment processing and updates property status.
     * @param request The payment details.
     * @return A confirmation message.
     */
    @Transactional
    public String initiateContractDeposit(PaymentRequest request, String userEmail) {

        // 1. Get the user and validate role
        User buyer = userService.findUserByEmail(userEmail)
                .orElseThrow(() -> new SecurityException("User not found."));
        
        // ROLE VALIDATION: Only BUYER can make deposits
        if (buyer.getRole() != com.SLIIT.apartment_sales_system.modal.Role.BUYER) {
            throw new SecurityException("Only buyers can make property deposits. Your role: " + buyer.getRole());
        }

        // 2. Fetch Property and Check Status
        Property property = propertyService.getListingById(request.getPropertyId())
                .orElseThrow(() -> new IllegalArgumentException("Property not found."));

        if (property.getStatus() != PropertyStatus.AVAILABLE) {
            return "Transaction failed: Property is already " + property.getStatus().toString();
        }

        // 2. MOCK EXTERNAL PAYMENT GATEWAY CALL
        boolean paymentSuccessful = mockExternalPaymentGateway(request.getAmount(), request.getPaymentMethodToken());

        if (paymentSuccessful) {
            // 3. Update Property Status to UNDER_CONTRACT
            property.setStatus(PropertyStatus.UNDER_CONTRACT);
            propertyRepository.save(property);

            // 4. --- NEW: Send Email Notification to Agent/Seller ---
            // buyer variable already exists from role validation above
            User agentOrSeller = property.getListedBy(); // The recipient

            String subject = "PROPERTY UNDER CONTRACT: Deposit Received for " + property.getTitle();
            String body = String.format(
                    "Dear %s,\n\n" +
                            "A deposit of %.2f has been successfully received for your property: %s (ID: %d).\n" +
                            "The property status has been updated to 'UNDER CONTRACT'.\n" +
                            "Buyer Name: %s\nBuyer Email: %s\n\n" +
                            "Please follow up with the Buyer to complete the sale.",
                    agentOrSeller.getFullName(),
                    request.getAmount(),
                    property.getTitle(),
                    property.getId(),
                    buyer.getFullName(),
                    buyer.getEmail()
            );
            emailService.sendEmail(agentOrSeller.getEmail(), subject, body);
            // --------------------------------------------------------

            return String.format(
                    "Successfully processed a deposit of %.2f. Property %d is now UNDER CONTRACT.",
                    request.getAmount(),
                    property.getId()
            );
        } else {
            // 5. Payment Failed
            return "Payment failed: The external payment gateway declined the transaction.";
        }
    }

    // This method simulates interacting with Stripe, PayPal, etc.
    private boolean mockExternalPaymentGateway(BigDecimal amount, String token) {
        // Mock success if the token starts with "mock_success"
        if (token != null && token.startsWith("mock_success")) {
            System.out.println("Mock Payment Success: " + amount);
            return true;
        } else {
            System.out.println("Mock Payment Failed: Invalid token or mock failure.");
            return false;
        }
    }
}
