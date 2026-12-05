package com.cashly.cashly_api.sales.orders.application.ports.out;

import com.cashly.cashly_api.shared.dto.PageResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface OrderProductCatalogGateway {
    Optional<ProductReference> findProduct(UUID productId);

    Set<UUID> findProductIdsByCurrentCategory(UUID categoryId);

    PageResponse<ProductEntry> findForCustomer(UUID customerId, String search,
            UUID categoryId, Boolean composite, Boolean withStock, int page,
            int size);

    record ProductReference(UUID id, String code, String name, UUID categoryId,
            String baseUnit, boolean sellByLot, String lotType,
            Integer unitsPerLot) {
        public ProductReference(UUID id, String code, String name,
                UUID categoryId) {
            this(id, code, name, categoryId, "UNIT", false, null, null);
        }
    }

    record ProductEntry(UUID id, String code, String name, UUID categoryId,
            String categoryName, boolean composite, boolean active,
            String photo, BigDecimal customerPrice, BigDecimal totalStock,
            List<Stock> stock, boolean sellByLot, String lotType,
            Integer unitsPerLot) {
        public ProductEntry {
            stock = List.copyOf(stock);
        }

        public ProductEntry(UUID id, String code, String name, UUID categoryId,
                String categoryName, boolean composite, boolean active,
                String photo, BigDecimal customerPrice, BigDecimal totalStock,
                List<Stock> stock) {
            this(id, code, name, categoryId, categoryName, composite, active,
                    photo, customerPrice, totalStock, stock, false, null, null);
        }
    }

    record Stock(UUID warehouseId, String warehouseCode, String warehouseName,
            BigDecimal quantity, BigDecimal reserved, BigDecimal available) {
    }
}
