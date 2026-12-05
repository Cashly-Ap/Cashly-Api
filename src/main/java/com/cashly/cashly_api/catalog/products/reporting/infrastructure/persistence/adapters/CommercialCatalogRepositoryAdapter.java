package com.cashly.cashly_api.catalog.products.reporting.infrastructure.persistence.adapters;

import com.cashly.cashly_api.catalog.products.reporting.infrastructure.persistence.repositories.CommercialCatalogJpaRepository;
import com.cashly.cashly_api.catalog.products.reporting.infrastructure.persistence.projections.CommercialCatalogProjection;
import com.cashly.cashly_api.catalog.products.reporting.application.dto.response.CommercialCatalogResponse;
import com.cashly.cashly_api.catalog.products.reporting.application.ports.out.CommercialCatalogRepositoryPort;
import com.cashly.cashly_api.catalog.products.reporting.application.dto.query.model.CommercialCatalogQuery;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

public class CommercialCatalogRepositoryAdapter
        implements
            CommercialCatalogRepositoryPort {

    private final CommercialCatalogJpaRepository jpaRepository;

    public CommercialCatalogRepositoryAdapter(
            CommercialCatalogJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<CommercialCatalogResponse> findCatalog(
            CommercialCatalogQuery query) {
        String search = (query.search() != null && !query.search().isBlank())
                ? query.search()
                : null;
        String priceTypeId = query.priceTypeId() != null
                ? query.priceTypeId().toString()
                : null;
        boolean allCategories = query.categoryIds() == null
                || query.categoryIds().isEmpty();
        boolean allWarehouses = query.warehouseIds() == null
                || query.warehouseIds().isEmpty();
        return jpaRepository.findCommercialCatalog(search, allCategories,
                ids(query.categoryIds()), allWarehouses,
                ids(query.warehouseIds()), priceTypeId, query.active()).stream()
                .map(this::toResponse).toList();
    }

    private CommercialCatalogResponse toResponse(
            CommercialCatalogProjection p) {
        BigDecimal taxRate = p.getTaxRate() != null
                ? p.getTaxRate()
                : BigDecimal.ZERO;
        BigDecimal pvp = p.getPrice() != null
                ? p.getPrice().multiply(BigDecimal.ONE
                        .add(taxRate.divide(BigDecimal.valueOf(100), 4,
                                RoundingMode.HALF_UP)))
                        .setScale(2, RoundingMode.HALF_UP)
                : null;
        BigDecimal stock = p.getStock() != null
                ? p.getStock()
                : BigDecimal.ZERO;
        return new CommercialCatalogResponse(UUID.fromString(p.getProductId()),
                p.getProductName(), p.getSku(), p.getDescription(),
                p.getPhoto(), UUID.fromString(p.getCategoryId()),
                p.getCategoryName(), p.getPrice(), taxRate, pvp, stock,
                p.getPriceTypeName(), p.getBaseUnit());
    }

    private List<String> ids(List<UUID> values) {
        return values == null || values.isEmpty()
                ? List.of("00000000-0000-0000-0000-000000000000")
                : values.stream().map(UUID::toString).toList();
    }
}
