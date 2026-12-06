package com.bookstore.order.controller;

import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bookstore.order.enums.OrderStatus;
import com.bookstore.order.enums.PaymentStatus;
import com.bookstore.order.request.OrderRequest;
import com.bookstore.order.response.OrderResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/order")
@Slf4j
public class OrderController {


    @PostMapping(path = "/create",
        produces = MediaType.APPLICATION_JSON_VALUE,
        consumes = MediaType.APPLICATION_JSON_VALUE   
    )
    public ResponseEntity<OrderResponse> createOrder(
        @AuthenticationPrincipal Jwt jwt,
            @RequestHeader("Idempotency-Key")
            @NotBlank(message = "Idempotency-Key header is required")
            @Size(max = 64, message = "Idempotency-Key cannot exceed 64 characters")
            String idempotencyKey,
        @Valid @RequestBody OrderRequest request) {
        // Access fields via auto-generated accessor methods (no 'get' prefix)
        OrderResponse response = OrderResponse.builder()
                .orderId(UUID.randomUUID())
                .status(OrderStatus.PENDING_PAYMENT)
                .paymentStatus(PaymentStatus.PENDING)
                .build();
        UUID customerId = UUID.fromString(jwt.getSubject());
        log.info("Creating order for customerId: {}, idempotencyKey: {}", customerId, idempotencyKey);
        return ResponseEntity.ok(response);
    }
}
