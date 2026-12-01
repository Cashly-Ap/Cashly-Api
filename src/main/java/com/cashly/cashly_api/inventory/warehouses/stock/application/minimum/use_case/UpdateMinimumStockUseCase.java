package com.cashly.cashly_api.inventory.warehouses.stock.application.minimum.use_case;

import com.cashly.cashly_api.catalog.products.application.ports.in.StockCatalogQuery;
import com.cashly.cashly_api.inventory.warehouses.stock.application.dto.response.WarehouseStockResponse;
import com.cashly.cashly_api.inventory.warehouses.stock.domain.entity.WarehouseStock;
import com.cashly.cashly_api.inventory.warehouses.stock.domain.repository.WarehouseStockRepository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

public class UpdateMinimumStockUseCase {

    private final WarehouseStockRepository stockRepository;
    private final StockCatalogQuery productCatalog;

    public UpdateMinimumStockUseCase(WarehouseStockRepository stockRepository,
            StockCatalogQuery productCatalog) {
        this.stockRepository = stockRepository;
        this.productCatalog = productCatalog;
    }

    @Transactional
    public WarehouseStockResponse execute(UUID warehouseId, UUID productId,
            BigDecimal minimumStock) {
        WarehouseStock stock = stockRepository
                .findByWarehouseIdAndProductIdForUpdate(warehouseId, productId)
                .orElseGet(() -> WarehouseStock.create(warehouseId, productId));
        stock.setMinimumStock(minimumStock);
        WarehouseStock saved = stockRepository.save(stock);
        var product = productCatalog.findProduct(productId).orElseThrow();
        return WarehouseStockResponse.from(saved, product.code(),
                product.name(), product.composite());
    }
}
