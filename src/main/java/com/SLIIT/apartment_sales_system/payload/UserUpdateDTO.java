package com.SLIIT.apartment_sales_system.payload;

import lombok.Data;

@Data
public class UserUpdateDTO {
    private String fullName;
    private String email; // Allow email change, but requires unique validation
    // Password change will be a separate, more secure endpoint later
}
