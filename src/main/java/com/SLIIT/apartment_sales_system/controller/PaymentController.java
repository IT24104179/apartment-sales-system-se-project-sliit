package com.SLIIT.apartment_sales_system.controller;

import com.SLIIT.apartment_sales_system.payload.PaymentRequest;
import com.SLIIT.apartment_sales_system.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Endpoint for a buyer to place a contract deposit
    @PostMapping("/deposit")
    public ResponseEntity<String> payDeposit(@RequestBody PaymentRequest request, Authentication authentication) {
        try {
            // The user initiating the payment is authenticated via JWT filter
            String confirmation = paymentService.initiateContractDeposit(request, authentication.getName());

            // Handle mock failure messages from the service layer
            if (confirmation.startsWith("Transaction failed") || confirmation.startsWith("Payment failed")) {
                return new ResponseEntity<>(confirmation, HttpStatus.BAD_REQUEST);
            }

            return ResponseEntity.ok(confirmation);
        } catch (IllegalArgumentException e) {
            // Property not found
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Internal error during payment process: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
