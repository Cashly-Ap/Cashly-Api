package com.cashly.cashly_api.catalog.products.application.queries.services;

import com.cashly.cashly_api.catalog.products.application.ports.in.StockCatalogEntry;
import com.cashly.cashly_api.catalog.products.application.ports.in.StockCatalogQuery;
import com.cashly.cashly_api.catalog.products.application.ports.in.StockCatalogSummary;
import com.cashly.cashly_api.catalog.products.domain.repository.ProductRepository;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class RepositoryStockCatalogQuery implements StockCatalogQuery {
    private final ProductRepository products;

    public RepositoryStockCatalogQuery(ProductRepository products) {
        this.products = products;
    }

    @Override
    public Optional<StockCatalogEntry> findProduct(UUID productId) {
        return products.findById(productId)
                .map(product -> new StockCatalogEntry(product.getId(),
                        product.getCode(), product.getName(),
                        product.getBaseUnit() != null
                                ? product.getBaseUnit().name()
                                : "UNIT",
                        product.isComposite(),
                        product.getComponents().stream().map(
                                component -> new StockCatalogEntry.Component(
                                        component.getComponentProductId(),
                                        component.getQuantity()))
                                .toList(),
                        product.isSellByLot(),
                        product.getLotType() != null
                                ? product.getLotType().name()
                                : null,
                        product.getUnitsPerLot()));
    }

    @Override
    public Map<UUID, StockCatalogSummary> findSummariesByIds(
            Collection<UUID> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return Map.of();
        }
        return products.findSummariesByIds(productIds).stream()
                .collect(Collectors.toMap(
                        com.cashly.cashly_api.catalog.products.domain.valueobjects.ProductSummary::id,
                        summary -> new StockCatalogSummary(summary.id(),
                                summary.code(), summary.name(),
                                summary.sellByLot(), summary.lotType(),
                                summary.unitsPerLot())));
    }
}
