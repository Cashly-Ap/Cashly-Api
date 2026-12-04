package com.cashly.cashly_api.infrastructure.seed.steps;

import static com.cashly.cashly_api.infrastructure.seed.SeedIds.*;

import com.cashly.cashly_api.catalog.products.infrastructure.persistence.entities.ProductEntity;
import com.cashly.cashly_api.catalog.products.infrastructure.persistence.entities.ProductPriceEntity;
import com.cashly.cashly_api.infrastructure.seed.SeedReferences;
import com.cashly.cashly_api.infrastructure.seed.SeedStep;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class V10ProductPricesSeed implements SeedStep {
    private final EntityManager entityManager;
    public V10ProductPricesSeed(EntityManager entityManager) {
        this.entityManager = entityManager;
    }
    @Override
    public int version() {
        return 10;
    }
    @Override
    public void seed() {
        UUID bundleId = id("product.breakfast-bundle");
        prices("coffee", PRODUCT_COFFEE, "6.50", "5.85", "6.00", "44.44",
                "38.00", "42.00");
        prices("water", PRODUCT_WATER, "1.00", "0.90", "0.95", "66.67",
                "60.00", "64.00");
        prices("bundle", bundleId, "8.00", "7.20", "7.50", "56.86", "52.00",
                "54.00");
        prices("screw", PRODUCT_SCREW, "0.12", "0.10", "0.11", "20.00",
                "0.00", "10.00");
        prices("cable", PRODUCT_CABLE, "0.40", "0.35", "0.38", "14.29",
                "0.00", "8.57");
        prices("flour", PRODUCT_FLOUR, "1.50", "1.30", "1.40", "25.00",
                "8.33", "16.67");
        prices("paint", PRODUCT_PAINT, "4.20", "3.80", "4.00", "20.00",
                "8.57", "14.29");
        prices("tile", PRODUCT_TILE, "9.50", "8.50", "9.00", "18.75",
                "6.25", "12.50");
        prices("coffee-bulk", PRODUCT_COFFEE_BULK, "5.00", "4.50", "4.75",
                "19.05", "7.14", "13.10");
    }

    private void prices(String key, UUID productId, String base,
            String wholesale, String special, String baseMargin,
            String wholesaleMargin, String specialMargin) {
        price(key + "-base", productId, id("price-type.base"), base, baseMargin);
        price(key + "-wholesale", productId, id("price-type.wholesale"),
                wholesale, wholesaleMargin);
        price(key + "-special", productId, id("price-type.special"), special,
                specialMargin);
    }

    private void price(String key, UUID productId, UUID priceTypeId,
            String amount, String margin) {
        UUID id = id("product-price." + key);
        if (entityManager.find(ProductPriceEntity.class, id) != null)
            return;
        Long existing = entityManager.createQuery("""
                select count(p) from ProductPriceEntity p
                where p.product.id = :productId
                and p.priceTypeId = :priceTypeId
                """, Long.class)
                .setParameter("productId", productId)
                .setParameter("priceTypeId", priceTypeId)
                .getSingleResult();
        if (existing > 0)
            return;
        var product = SeedReferences.findOrWarn(entityManager,
                ProductEntity.class, productId, "product " + productId);
        if (product == null)
            return;
        var price = new ProductPriceEntity();
        price.setId(id);
        price.setProduct(product);
        price.setPriceTypeId(priceTypeId);
        price.setPrice(new BigDecimal(amount));
        price.setProfitMargin(new BigDecimal(margin));
        entityManager.persist(price);
    }
}
