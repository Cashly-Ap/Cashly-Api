package com.cashly.cashly_api.inventory.warehouses.reporting.infrastructure.persistence.adapters;

import com.cashly.cashly_api.inventory.warehouses.reporting.infrastructure.persistence.repositories.CatalogReportJpaRepository;
import com.cashly.cashly_api.inventory.warehouses.reporting.infrastructure.persistence.projections.CatalogReportProjection;

import com.cashly.cashly_api.shared.infrastructure.pagination.PageResponseMapper;

import com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.response.CatalogReportResponse;
import com.cashly.cashly_api.inventory.warehouses.reporting.application.ports.out.CatalogReportRepositoryPort;
import com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.query.model.CatalogReportQuery;
import com.cashly.cashly_api.shared.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class CatalogReportRepositoryAdapter
        implements
            CatalogReportRepositoryPort {

    private final CatalogReportJpaRepository catalogReportJpaRepository;

    public CatalogReportRepositoryAdapter(
            CatalogReportJpaRepository catalogReportJpaRepository) {
        this.catalogReportJpaRepository = catalogReportJpaRepository;
    }

    @Override
    public PageResponse<CatalogReportResponse> findCatalog(
            CatalogReportQuery query) {
        PageRequest pageable = PageRequest.of(query.page(), query.size());
        boolean allCategories = query.categoryIds() == null
                || query.categoryIds().isEmpty();
        boolean allWarehouses = query.warehouseIds() == null
                || query.warehouseIds().isEmpty();
        Page<CatalogReportProjection> page = catalogReportJpaRepository
                .findCatalog(query.search(), allCategories,
                        ids(query.categoryIds()), allWarehouses,
                        ids(query.warehouseIds()), query.composite(),
                        query.withStock(), query.lowStock(), pageable);
        Page<CatalogReportResponse> mapped = page.map(this::toResponse);
        return PageResponseMapper.from(mapped);
    }

    private CatalogReportResponse toResponse(CatalogReportProjection p) {
        return new CatalogReportResponse(UUID.fromString(p.getProductId()),
                p.getProductName(), p.getSku(),
                UUID.fromString(p.getCategoryId()), p.getCategoryName(),
                p.getComposite(),
                p.getQuantity() != null ? p.getQuantity() : BigDecimal.ZERO,
                p.getMinimumStock() != null ? p.getMinimumStock()
                        : BigDecimal.ZERO,
                p.getActive(), p.getBaseUnit());
    }

    private List<String> ids(List<UUID> values) {
        return values == null || values.isEmpty()
                ? List.of("00000000-0000-0000-0000-000000000000")
                : values.stream().map(UUID::toString).toList();
    }
}
