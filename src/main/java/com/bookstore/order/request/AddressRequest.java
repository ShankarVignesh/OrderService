package com.bookstore.order.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * AddressRequest
 */
public record AddressRequest(

    @NotBlank(message = "Recipient full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    String fullName,

    // E.164 international format (e.g., "+919876543210") required by SMS/courier gateways
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+[1-9]\\d{7,14}$", message = "Phone number must be in E.164 format (e.g., +919876543210)")
    String phoneNumber,

    // Optional: useful for delivery updates when ordering as a guest
    @Email(message = "Invalid email format")
    @Size(max = 150)
    String email,

    @NotBlank(message = "Address line 1 is required")
    @Size(max = 150, message = "Address line 1 cannot exceed 150 characters")
    String addressLine1,

    // Apartment, suite, floor, building name
    @Size(max = 150, message = "Address line 2 cannot exceed 150 characters")
    String addressLine2,

    // Common in Indian and APAC logistics for last-mile courier routing
    @Size(max = 100, message = "Landmark cannot exceed 100 characters")
    String landmark,

    @NotBlank(message = "City is required")
    @Size(max = 80, message = "City cannot exceed 80 characters")
    String city,

    // State, province, or region (e.g., "Tamil Nadu" or "TN")
    @NotBlank(message = "State or province is required")
    @Size(max = 80, message = "State cannot exceed 80 characters")
    String state,

    // Kept as String (never Integer) so leading zeros (e.g., "07001") and alphanumeric codes (UK/Canada) aren't lost
    @NotBlank(message = "Postal code is required")
    @Pattern(regexp = "^[A-Za-z0-9\\s-]{3,12}$", message = "Invalid postal/PIN code format")
    String postalCode,

    // ISO 3166-1 alpha-2 country code (e.g., "IN", "US", "GB")
    @NotBlank(message = "Country code is required")
    @Pattern(regexp = "^[A-Z]{2}$", message = "Country code must be a 2-letter ISO code (e.g., IN, US)")
    String countryCode,

    // Optional: "HOME", "WORK", "OTHER"
    @Pattern(regexp = "^(HOME|WORK|OTHER)$", message = "Address type must be HOME, WORK, or OTHER")
    String addressType
) {
}    
