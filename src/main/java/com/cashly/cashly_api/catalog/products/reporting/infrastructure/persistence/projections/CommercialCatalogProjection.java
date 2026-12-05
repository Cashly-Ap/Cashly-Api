package com.cashly.cashly_api.catalog.products.reporting.infrastructure.persistence.projections;

import java.math.BigDecimal;

public interface CommercialCatalogProjection {
    String getProductId();
    String getProductName();
    String getSku();
    String getDescription();
    String getPhoto();
    String getCategoryId();
    String getCategoryName();
    BigDecimal getPrice();
    String getPriceTypeName();
    BigDecimal getTaxRate();
    BigDecimal getStock();
    String getBaseUnit();
}
