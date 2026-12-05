package com.cashly.cashly_api.inventory.warehouses.reporting.infrastructure.persistence.adapters;

import com.cashly.cashly_api.inventory.warehouses.reporting.infrastructure.persistence.repositories.MovementsReportJpaRepository;
import com.cashly.cashly_api.inventory.warehouses.reporting.infrastructure.persistence.projections.MovementsReportProjection;

import com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.response.MovementReportResponse;
import com.cashly.cashly_api.inventory.warehouses.reporting.application.ports.out.MovementsReportRepositoryPort;
import com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.query.model.MovementsPdfQuery;

import java.util.List;
import java.util.UUID;

public class MovementsReportRepositoryAdapter
        implements
            MovementsReportRepositoryPort {

    private final MovementsReportJpaRepository jpaRepository;

    public MovementsReportRepositoryAdapter(
            MovementsReportJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<MovementReportResponse> findAllForPdf(MovementsPdfQuery query) {
        boolean allWarehouses = query.warehouseIds() == null
                || query.warehouseIds().isEmpty();
        List<String> warehouseIds = allWarehouses
                ? List.of("00000000-0000-0000-0000-000000000000")
                : query.warehouseIds().stream()
                        .map(java.util.UUID::toString).toList();
        boolean allCategories = query.categoryIds() == null
                || query.categoryIds().isEmpty();
        List<String> categoryIds = allCategories
                ? List.of("00000000-0000-0000-0000-000000000000")
                : query.categoryIds().stream()
                        .map(java.util.UUID::toString).toList();
        boolean allMovementTypes = query.movementTypes() == null
                || query.movementTypes().isEmpty();
        List<String> movementTypes = allMovementTypes
                ? List.of("__ALL__")
                : query.movementTypes();
        List<MovementsReportProjection> projections = jpaRepository
                .findAllForPdf(
                        allWarehouses, warehouseIds,
                        query.productId() != null
                                ? query.productId().toString()
                                : null,
                        allCategories, categoryIds,
                        allMovementTypes, movementTypes,
                        query.dateFrom(), query.dateTo());
        return projections.stream().map(this::toResponse).toList();
    }

    private MovementReportResponse toResponse(MovementsReportProjection p) {
        return new MovementReportResponse(UUID.fromString(p.getMovementId()),
                p.getWarehouseName(), p.getProductName(), p.getSku(),
                p.getMovementType(), p.getQuantity(), p.getPreviousStock(),
                p.getNewStock(), p.getMinimumStock(), p.getNotes(),
                p.getCreatedAt(), p.getBaseUnit());
    }
}
