package com.cashly.cashly_api.inventory.warehouses.reporting.infrastructure.persistence.projections;

import java.math.BigDecimal;

public interface CatalogReportProjection {
    String getProductId();
    String getProductName();
    String getSku();
    String getCategoryId();
    String getCategoryName();
    Boolean getComposite();
    BigDecimal getQuantity();
    BigDecimal getMinimumStock();
    Boolean getActive();
    String getBaseUnit();
}
