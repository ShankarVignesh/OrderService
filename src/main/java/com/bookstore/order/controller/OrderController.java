package com.bookstore.order.controller;

import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bookstore.order.enums.OrderStatus;
import com.bookstore.order.enums.PaymentStatus;
import com.bookstore.order.request.OrderRequest;
import com.bookstore.order.response.OrderResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/order")
public class OrderController {

    @PostMapping(path = "/create",
        produces = MediaType.APPLICATION_JSON_VALUE,
        consumes = MediaType.APPLICATION_JSON_VALUE   
    )
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        // Access fields via auto-generated accessor methods (no 'get' prefix)
        OrderResponse response = OrderResponse.builder()
                .orderId(UUID.randomUUID())
                .status(OrderStatus.PENDING_PAYMENT)
                .paymentStatus(PaymentStatus.PENDING)
                .build();
        return ResponseEntity.ok(response);
    }
}
