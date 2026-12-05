package com.cashly.cashly_api.sales.invoices.invoices.application.ports.out;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
public interface InvoiceCatalogGateway {
    Optional<Product> findProduct(UUID productId);
    default Map<UUID, Product> findProducts(Collection<UUID> productIds) {
        return Map.of();
    }
    record Product(UUID id, String name, String code, String baseUnit,
            boolean sellByLot, String lotType, Integer unitsPerLot) {
        public Product(UUID id, String name, String code) {
            this(id, name, code, "UNIT", false, null, null);
        }
    }
}