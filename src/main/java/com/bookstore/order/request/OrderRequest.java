package com.bookstore.order.request;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record OrderRequest(

    // Optional: pass cartId if checking out from a cart; omit for direct "Buy Now"
    String cartId,

    @NotEmpty(message = "Order must contain at least one item")
    @Valid
    List<OrderItemRequest> items,

    @NotNull(message = "Shipping address is required")
    @Valid
    AddressRequest shippingAddress,

    // Optional: defaults to shippingAddress in service layer if null
    @Valid
    AddressRequest billingAddress,

    @NotBlank(message = "Currency code is required")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Must be a 3-letter ISO currency code (e.g., INR, USD)")
    String currency,

    // Client's expected total so backend can reject if a price changed right before checkout
    @NotNull(message = "Expected total amount is required")
    @DecimalMin(value = "0.00", inclusive = false)
    BigDecimal expectedTotalAmount,

    @NotBlank(message = "Payment method or intent ID is required")
    String paymentIntentId,

    String couponCode
) {
}
