package com.cashly.cashly_api.infrastructure.seed.steps;

import static com.cashly.cashly_api.infrastructure.seed.SeedIds.*;

import com.cashly.cashly_api.infrastructure.seed.SeedStep;
import com.cashly.cashly_api.inventory.warehouses.management.infrastructure.persistence.entities.WarehouseEntity;
import com.cashly.cashly_api.inventory.warehouses.stock.domain.valueobjects.MovementType;
import com.cashly.cashly_api.inventory.warehouses.stock.domain.valueobjects.ReferenceType;
import com.cashly.cashly_api.inventory.warehouses.stock.infrastructure.persistence.entities.StockMovementEntity;
import com.cashly.cashly_api.inventory.warehouses.stock.infrastructure.persistence.entities.WarehouseStockEntity;
import com.cashly.cashly_api.partners.customers.warehouse_access.infrastructure.persistence.entities.CustomerWarehouseAccessEntity;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class V09WarehousesSeed implements SeedStep {
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 1, 6,
            8, 0);
    private final EntityManager entityManager;
    public V09WarehousesSeed(EntityManager entityManager) {
        this.entityManager = entityManager;
    }
    @Override
    public int version() {
        return 9;
    }

    @Override
    public void seed() {
        warehouse(WAREHOUSE_MAIN, "MAIN", "Main warehouse");
        warehouse(WAREHOUSE_RESERVE, "RESERVE", "Reserve warehouse");
        stock("main-coffee", WAREHOUSE_MAIN, PRODUCT_COFFEE, 120, 20);
        stock("main-water", WAREHOUSE_MAIN, PRODUCT_WATER, 200, 30);
        stock("main-bundle", WAREHOUSE_MAIN, id("product.breakfast-bundle"),
                25, 5);
        stock("reserve-coffee", WAREHOUSE_RESERVE, PRODUCT_COFFEE, 10, 10);
        stock("reserve-water", WAREHOUSE_RESERVE, PRODUCT_WATER, 80, 15);
        stock("reserve-bundle", WAREHOUSE_RESERVE,
                id("product.breakfast-bundle"), 15, 5);
        stock("main-screw", WAREHOUSE_MAIN, PRODUCT_SCREW, 500, 50);
        stock("main-cable", WAREHOUSE_MAIN, PRODUCT_CABLE, 5000, 500);
        stock("main-flour", WAREHOUSE_MAIN, PRODUCT_FLOUR, 500, 50);
        stock("main-paint", WAREHOUSE_MAIN, PRODUCT_PAINT, 200, 20);
        stock("main-tile", WAREHOUSE_MAIN, PRODUCT_TILE, 300, 30);
        stock("main-coffee-bulk", WAREHOUSE_MAIN, PRODUCT_COFFEE_BULK, 100,
                10);
        stock("reserve-screw", WAREHOUSE_RESERVE, PRODUCT_SCREW, 200, 20);
        stock("reserve-cable", WAREHOUSE_RESERVE, PRODUCT_CABLE, 2000, 200);
        stock("reserve-flour", WAREHOUSE_RESERVE, PRODUCT_FLOUR, 200, 20);
        stock("reserve-paint", WAREHOUSE_RESERVE, PRODUCT_PAINT, 80, 8);
        stock("reserve-tile", WAREHOUSE_RESERVE, PRODUCT_TILE, 120, 12);
        stock("reserve-coffee-bulk", WAREHOUSE_RESERVE, PRODUCT_COFFEE_BULK,
                40, 4);
        movement("coffee-entry", WAREHOUSE_MAIN, PRODUCT_COFFEE, 120);
        movement("water-entry", WAREHOUSE_MAIN, PRODUCT_WATER, 200);
        movement("bundle-entry", WAREHOUSE_MAIN, id("product.breakfast-bundle"),
                25);
        movement("reserve-coffee-entry", WAREHOUSE_RESERVE, PRODUCT_COFFEE,
                10);
        movement("reserve-water-entry", WAREHOUSE_RESERVE, PRODUCT_WATER, 80);
        movement("reserve-bundle-entry", WAREHOUSE_RESERVE,
                id("product.breakfast-bundle"), 15);
        movement("screw-entry", WAREHOUSE_MAIN, PRODUCT_SCREW, 500);
        movement("cable-entry", WAREHOUSE_MAIN, PRODUCT_CABLE, 5000);
        movement("flour-entry", WAREHOUSE_MAIN, PRODUCT_FLOUR, 500);
        movement("paint-entry", WAREHOUSE_MAIN, PRODUCT_PAINT, 200);
        movement("tile-entry", WAREHOUSE_MAIN, PRODUCT_TILE, 300);
        movement("coffee-bulk-entry", WAREHOUSE_MAIN, PRODUCT_COFFEE_BULK, 100);
        movement("reserve-screw-entry", WAREHOUSE_RESERVE, PRODUCT_SCREW, 200);
        movement("reserve-cable-entry", WAREHOUSE_RESERVE, PRODUCT_CABLE, 2000);
        movement("reserve-flour-entry", WAREHOUSE_RESERVE, PRODUCT_FLOUR, 200);
        movement("reserve-paint-entry", WAREHOUSE_RESERVE, PRODUCT_PAINT, 80);
        movement("reserve-tile-entry", WAREHOUSE_RESERVE, PRODUCT_TILE, 120);
        movement("reserve-coffee-bulk-entry", WAREHOUSE_RESERVE,
                PRODUCT_COFFEE_BULK, 40);
        access("customer-one-main", CUSTOMER_ONE, WAREHOUSE_MAIN);
        access("customer-two-main", CUSTOMER_TWO, WAREHOUSE_MAIN);
    }

    private void warehouse(UUID id, String code, String name) {
        if (entityManager.find(WarehouseEntity.class, id) != null)
            return;
        var entity = new WarehouseEntity();
        entity.setId(id);
        entity.setCode(code);
        entity.setName(name);
        entity.setAddress("Avenida Principal");
        entity.setState("Distrito Capital");
        entity.setMunicipality("Libertador");
        entity.setPostalCode("1010");
        entity.setActive(true);
        entity.setCreatedAt(CREATED_AT);
        entity.setUpdatedAt(CREATED_AT);
        entityManager.persist(entity);
    }

    private void stock(String key, UUID warehouseId, UUID productId,
            int quantity, int minimumStock) {
        UUID id = id("warehouse-stock." + key);
        if (entityManager.find(WarehouseStockEntity.class, id) != null)
            return;
        var entity = new WarehouseStockEntity();
        entity.setId(id);
        entity.setWarehouseId(warehouseId);
        entity.setProductId(productId);
        entity.setQuantity(java.math.BigDecimal.valueOf(quantity));
        entity.setReserved(java.math.BigDecimal.ZERO);
        entity.setMinimumStock(java.math.BigDecimal.valueOf(minimumStock));
        entity.setLastMovementAt(CREATED_AT);
        entity.setUpdatedAt(CREATED_AT);
        entityManager.persist(entity);
    }

    private void movement(String key, UUID warehouseId, UUID productId,
            int quantity) {
        UUID id = id("stock-movement." + key);
        if (entityManager.find(StockMovementEntity.class, id) != null)
            return;
        var entity = new StockMovementEntity();
        entity.setId(id);
        entity.setWarehouseId(warehouseId);
        entity.setProductId(productId);
        entity.setMovementType(MovementType.ENTRY);
        entity.setQuantity(java.math.BigDecimal.valueOf(quantity));
        entity.setPreviousStock(java.math.BigDecimal.ZERO);
        entity.setNewStock(java.math.BigDecimal.valueOf(quantity));
        entity.setReferenceType(ReferenceType.MANUAL);
        entity.setReferenceNumber("SEED");
        entity.setNotes("Opening stock");
        entity.setCreatedAt(CREATED_AT);
        entityManager.persist(entity);
    }

    private void access(String key, UUID customerId, UUID warehouseId) {
        UUID id = id("warehouse-access." + key);
        if (entityManager.find(CustomerWarehouseAccessEntity.class, id) != null)
            return;
        var entity = new CustomerWarehouseAccessEntity();
        entity.setId(id);
        entity.setCustomerId(customerId);
        entity.setWarehouseId(warehouseId);
        entity.setGrantedAt(CREATED_AT);
        entity.setGrantedBy(ADMIN_USER);
        entityManager.persist(entity);
    }
}
