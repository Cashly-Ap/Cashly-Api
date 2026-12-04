package com.cashly.cashly_api.sales.quotes.application.dto.response;

import java.math.BigDecimal;

public record QuoteProductResponse(String id, String code, String name,
        String categoryId, String categoryName, boolean composite,
        boolean active, String photo, BigDecimal customerPrice,
        boolean sellByLot, String lotType, Integer unitsPerLot) {
    public QuoteProductResponse(String id, String code, String name,
            String categoryId, String categoryName, boolean composite,
            boolean active, String photo, BigDecimal customerPrice) {
        this(id, code, name, categoryId, categoryName, composite, active,
                photo, customerPrice, false, null, null);
    }
}
