package com.cashly.cashly_api.infrastructure.seed.steps;

import static com.cashly.cashly_api.infrastructure.seed.SeedIds.*;

import com.cashly.cashly_api.catalog.products.infrastructure.persistence.entities.ProductComponentEntity;
import com.cashly.cashly_api.catalog.products.infrastructure.persistence.entities.ProductEntity;
import com.cashly.cashly_api.infrastructure.seed.SeedStep;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class V08ProductsSeed implements SeedStep {
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 1, 5,
            8, 0);
    private static final BigDecimal IVA_RATE = new BigDecimal("16.00");
    private final EntityManager entityManager;
    public V08ProductsSeed(EntityManager entityManager) {
        this.entityManager = entityManager;
    }
    @Override
    public int version() {
        return 8;
    }

    @Override
    public void seed() {
        persistSimple(PRODUCT_COFFEE, "PRD-0001", "Ground coffee",
                CATEGORY_DRINKS, "4.50");
        persistSimple(PRODUCT_WATER, "PRD-0002", "Mineral water",
                CATEGORY_DRINKS, "0.60");
        persistUnitLot(PRODUCT_SCREW, "PRD-0004", "Steel screw 1/4",
                CATEGORY_HARDWARE, "0.10", "BOX", 5);
        persistMeasured(PRODUCT_CABLE, "PRD-0005", "Electrical cable 12 AWG",
                CATEGORY_HARDWARE, "0.35", "CM");
        persistMeasured(PRODUCT_FLOUR, "PRD-0006", "Wheat flour",
                CATEGORY_FOOD, "1.20", "KG");
        persistMeasured(PRODUCT_PAINT, "PRD-0007", "White paint",
                CATEGORY_BUILDING, "3.50", "L");
        persistMeasured(PRODUCT_TILE, "PRD-0008", "Ceramic tile",
                CATEGORY_BUILDING, "8.00", "M2");
        persistUnitLot(PRODUCT_COFFEE_BULK, "PRD-0009", "Coffee bulk bag",
                CATEGORY_DRINKS, "4.20", "BAG", 10);
        UUID bundleId = id("product.breakfast-bundle");
        if (entityManager.find(ProductEntity.class, bundleId) == null) {
            var bundle = product(bundleId, "PRD-0003", "Breakfast bundle",
                    CATEGORY_FOOD, "5.10", true);
            addComponent(bundle, PRODUCT_COFFEE, 1, "coffee");
            addComponent(bundle, PRODUCT_WATER, 2, "water");
            entityManager.persist(bundle);
        }
    }

    private void persistSimple(UUID id, String code, String name,
            UUID categoryId, String purchasePrice) {
        if (entityManager.find(ProductEntity.class, id) == null)
            entityManager.persist(
                    product(id, code, name, categoryId, purchasePrice, false));
    }

    private void persistMeasured(UUID id, String code, String name,
            UUID categoryId, String purchasePrice, String baseUnit) {
        if (entityManager.find(ProductEntity.class, id) != null) {
            return;
        }
        var product = product(id, code, name, categoryId, purchasePrice,
                false);
        product.setBaseUnit(baseUnit);
        entityManager.persist(product);
    }

    private void persistUnitLot(UUID id, String code, String name,
            UUID categoryId, String purchasePrice, String lotType,
            int unitsPerLot) {
        if (entityManager.find(ProductEntity.class, id) != null) {
            return;
        }
        var product = product(id, code, name, categoryId, purchasePrice,
                false);
        product.setBaseUnit("UNIT");
        product.setSellByLot(true);
        product.setLotType(lotType);
        product.setUnitsPerLot(unitsPerLot);
        entityManager.persist(product);
    }

    private static ProductEntity product(UUID id, String code, String name,
            UUID categoryId, String price, boolean composite) {
        var product = new ProductEntity();
        product.setId(id);
        product.setCode(code);
        product.setName(name);
        product.setDescription("Deterministic seed product");
        product.setCategoryId(categoryId);
        product.setComposite(composite);
        product.setActive(true);
        product.setPurchasePrice(new BigDecimal(price));
        product.setTaxRate(IVA_RATE);
        product.setCreatedAt(CREATED_AT);
        product.setUpdatedAt(CREATED_AT);
        return product;
    }

    private static void addComponent(ProductEntity parent, UUID componentId,
            int quantity, String key) {
        var component = new ProductComponentEntity();
        component.setId(id("product-component." + key));
        component.setProduct(parent);
        component.setComponentProductId(componentId);
        component.setQuantity(BigDecimal.valueOf(quantity));
        parent.getComponents().add(component);
    }
}
