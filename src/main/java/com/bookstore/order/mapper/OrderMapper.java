package com.bookstore.order.mapper;

import com.bookstore.order.entity.Order;
import com.bookstore.order.entity.OrderItem;
import com.bookstore.order.request.AddressRequest;
import com.bookstore.order.request.OrderItemRequest;
import com.bookstore.order.request.OrderRequest;
import com.bookstore.order.response.AddressResponse;
import com.bookstore.order.response.OrderItemResponse;
import com.bookstore.order.response.OrderResponse;
import com.bookstore.order.response.PriceSummary;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(componentModel = "spring", imports = UUID.class)
public interface OrderMapper {

    // Auto-maps: cartId, currency, couponCode, paymentIntentId, shippingAddress, items
    // =========================================================================
    // 1. REQUEST RECORD -> JPA ENTITY
    // =========================================================================
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orderNumber", expression = "java(generateOrderNumber())")
    @Mapping(target = "status", constant = "PENDING_PAYMENT")
    @Mapping(target = "paymentStatus", constant = "PENDING")
    @Mapping(target = "customerId", source = "customerId")
    @Mapping(target = "idempotencyKey", source = "idempotencyKey")
    @Mapping(target = "totalAmount", source = "verifiedTotalAmount")
    @Mapping(target = "billingAddress", expression = "java(request.billingAddress() != null ? request.billingAddress() : request.shippingAddress())")
    @Mapping(target = "paymentTransactionId", ignore = true)
    @Mapping(target = "deliveryInstructions", ignore = true)
    @Mapping(target = "estimatedDeliveryAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Order toEntity(
            OrderRequest request,
            UUID customerId,
            String idempotencyKey,
            BigDecimal verifiedTotalAmount
    );

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "bookId", source = "productId")    
    @Mapping(target = "subtotal", expression = "java(itemReq.unitPrice().multiply(BigDecimal.valueOf(itemReq.quantity())))")
    OrderItem toItemEntity(OrderItemRequest itemReq);

    @AfterMapping
    default void linkOrderItems(@MappingTarget Order order) {
        if (order.getItems() != null) {
            order.getItems().forEach(item -> item.setOrder(order));
        }
    }

        // =========================================================================
    // 2. JPA ENTITY -> RESPONSE RECORD
    // =========================================================================
    // Auto-maps: orderId, orderNumber, status, paymentStatus, currency, items,
    // shippingAddress, paymentMethod, paymentTransactionId, couponCode,
    // deliveryInstructions, estimatedDeliveryAt, createdAt, updatedAt
    @Mapping(target = "priceSummary", source = "order", qualifiedByName = "toPriceSummary")
    OrderResponse toResponse(Order order);

    OrderItemResponse toItemResponse(OrderItem item);

    AddressResponse toAddressResponse(AddressRequest address);

    // =========================================================================
    // 3. HELPER & TYPE CONVERSION METHODS
    // =========================================================================
    @Named("toPriceSummary")
    default PriceSummary toPriceSummary(Order order) {
        // Adjust constructor/builder fields to match your exact PriceSummary record
        return PriceSummary.builder()
                .subtotal(order.getTotalAmount())
                .build();
    }

    // Automatically converts JPA OffsetDateTime -> Response Instant (UTC)
    default Instant map(OffsetDateTime value) {
        return value == null ? null : value.toInstant();
    }

    // Generates format matching your comment: "ORD-20261205-84920"
    default String generateOrderNumber() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        int randomPart = (int) (Math.random() * 90000) + 10000;
        return "ORD-" + datePart + "-" + randomPart;
    }
}