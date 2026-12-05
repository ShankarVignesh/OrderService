package com.bookstore.order.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.bookstore.order.enums.OrderStatus;
import com.bookstore.order.enums.PaymentStatus;

import lombok.Builder;

@Builder
public record OrderResponse(

    UUID orderId,

    // Human-readable reference shown on UI, emails, and invoices (e.g., "ORD-20261205-84920")
    String orderNumber,

    // Order lifecycle state: PENDING_PAYMENT, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED
    OrderStatus status,

    // Payment state: PENDING, AUTHORIZED, CAPTURED, FAILED, REFUNDED
    PaymentStatus paymentStatus,

    String currency,

    // Authoritative server-calculated financial breakdown
    PriceSummary priceSummary,

    // Confirmed line items with point-in-time product snapshots
    List<OrderItemResponse> items,

    // Immutable snapshot of the shipping address at the time of purchase
    AddressResponse shippingAddress,

    String paymentMethod,
    String paymentTransactionId,
    String couponCode,
    String deliveryInstructions,

    // Estimated delivery window (nullable until carrier/warehouse confirms)
    Instant estimatedDeliveryAt,

    // Always return UTC timestamps in ISO-8601 format (e.g., "2026-12-05T13:12:00Z")
    Instant createdAt,
    Instant updatedAt
) {
     public OrderResponse {
        items = items == null ? List.of() : List.copyOf(items);
    }
}
