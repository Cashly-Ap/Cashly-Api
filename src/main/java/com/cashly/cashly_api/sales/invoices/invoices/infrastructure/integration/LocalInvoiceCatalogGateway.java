package com.cashly.cashly_api.sales.invoices.invoices.infrastructure.integration;

import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.InvoiceCatalogGateway;
import com.cashly.cashly_api.catalog.products.application.ports.in.StockCatalogQuery;
import org.springframework.stereotype.Component;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class LocalInvoiceCatalogGateway implements InvoiceCatalogGateway {
    private final StockCatalogQuery products;

    public LocalInvoiceCatalogGateway(StockCatalogQuery products) {
        this.products = products;
    }

    @Override
    public Optional<Product> findProduct(UUID id) {
        return products.findProduct(id).map(product -> new Product(product.id(),
                product.name(), product.code(), product.baseUnit(),
                product.sellByLot(), product.lotType(),
                product.unitsPerLot()));
    }

    @Override
    public Map<UUID, Product> findProducts(Collection<UUID> productIds) {
        return productIds.stream().map(this::findProduct)
                .flatMap(Optional::stream)
                .collect(Collectors.toMap(Product::id, product -> product));
    }
}
