package com.bookstore.order.service;

import com.bookstore.order.entity.Order;
import com.bookstore.order.mapper.OrderMapper;
import com.bookstore.order.repository.OrderRepository;
import com.bookstore.order.request.OrderItemRequest;
import com.bookstore.order.request.OrderRequest;
import com.bookstore.order.response.OrderResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    public OrderService(OrderRepository orderRepository, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
    }
   @Transactional
    public OrderResponse createOrder(OrderRequest request, UUID customerId, String idempotencyKey) {
        // 1. Fast-path check for normal retries
        Optional<Order> existing = orderRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return orderMapper.toResponse(existing.get());
        }

        // 2. Validate prices & map request -> entity
        BigDecimal calculatedTotal = calculateAndValidateTotal(request);
        Order order = orderMapper.toEntity(request, customerId, idempotencyKey, calculatedTotal);

        // 3. Save (if a simultaneous duplicate arrives, DataIntegrityViolationException bubbles up cleanly)
        Order savedOrder = orderRepository.saveAndFlush(order);
        return orderMapper.toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderByIdempotencyKey(String idempotencyKey) {
        return orderRepository.findByIdempotencyKey(idempotencyKey)
                .map(orderMapper::toResponse)
                .orElseThrow(() -> new IllegalArgumentException("Order not found for idempotency key"));
    }


    @Transactional(readOnly = true)
    public Order getOrderByNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderNumber));
    }

    private BigDecimal calculateAndValidateTotal(OrderRequest request) {
        BigDecimal itemsTotal = BigDecimal.ZERO;

        for (OrderItemRequest item : request.items()) {
            // TODO: Fetch live unit price from BookRepository/CatalogService instead of request
            BigDecimal liveUnitPrice = item.unitPrice();
            BigDecimal lineTotal = liveUnitPrice.multiply(BigDecimal.valueOf(item.quantity()));
            itemsTotal = itemsTotal.add(lineTotal);
        }

        // TODO: Apply coupon discount if request.couponCode() is present

        // Compare server total with client's expectedTotalAmount (using compareTo for BigDecimal scale safety)
        if (itemsTotal.compareTo(request.expectedTotalAmount()) != 0) {
            throw new IllegalStateException(
                    "Price mismatch: expected " + request.expectedTotalAmount() + " but actual total is " + itemsTotal
            );
        }

        return itemsTotal;
    }
}