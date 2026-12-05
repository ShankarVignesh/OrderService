package com.bookstore.order.response;

import java.math.BigDecimal;

public record PriceSummary( 
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal taxAmount,
        BigDecimal shippingFee,
        BigDecimal grandTotal
    ) {

}
