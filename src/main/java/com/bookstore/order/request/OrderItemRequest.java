package com.bookstore.order.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * OrderItemRequest
 */
public record OrderItemRequest(

     @NotNull(message = "Product ID is required")
    String productId,

    // Stock Keeping Unit (e.g., "TSHIRT-BLK-L") for inventory reservation
    @NotBlank(message = "SKU code is required")
    @Size(max = 64, message = "SKU code cannot exceed 64 characters")
    String skuCode,

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Max(value = 100, message = "Quantity cannot exceed 100 per line item")
    Integer quantity,

    // Snapshot of the unit price shown to the customer at checkout
    // Server still fetches the authoritative price from Catalog/Pricing service
    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.00", inclusive = true, message = "Unit price cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Invalid monetary format")
    BigDecimal unitPrice,

    // Optional: item-level coupon or promotional code
    @Size(max = 32)
    String promoCode
) {

}
