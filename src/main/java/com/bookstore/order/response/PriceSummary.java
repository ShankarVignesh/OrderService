package com.bookstore.order.response;

import java.math.BigDecimal;

import lombok.Builder;

@Builder 
public record PriceSummary( 
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal taxAmount,
        BigDecimal shippingFee,
        BigDecimal grandTotal
    ) {

}
