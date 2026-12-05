package com.cashly.cashly_api.sales.quotes.application.get.use_case;

import com.cashly.cashly_api.sales.quotes.application.ports.out.QuoteProductCatalogGateway;
import com.cashly.cashly_api.sales.quotes.application.ports.out.QuoteWarehouseGateway;
import com.cashly.cashly_api.sales.quotes.application.dto.response.QuoteDetailResponse;
import com.cashly.cashly_api.sales.quotes.application.mappers.QuoteMapper;
import com.cashly.cashly_api.sales.quotes.domain.entity.Quote;
import com.cashly.cashly_api.sales.quotes.domain.entity.QuoteLine;
import com.cashly.cashly_api.sales.quotes.domain.exceptions.QuoteNotFoundException;
import com.cashly.cashly_api.sales.quotes.domain.repository.QuoteRepository;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class GetQuoteByIdUseCase {

    private final QuoteRepository quoteRepository;
    private final QuoteWarehouseGateway warehouses;
    private final QuoteProductCatalogGateway products;

    public GetQuoteByIdUseCase(QuoteRepository quoteRepository,
            QuoteWarehouseGateway warehouses,
            QuoteProductCatalogGateway products) {
        this.quoteRepository = quoteRepository;
        this.warehouses = warehouses;
        this.products = products;
    }

    public QuoteDetailResponse execute(UUID id) {
        Quote quote = quoteRepository.findById(id)
                .orElseThrow(() -> new QuoteNotFoundException(id));

        Map<UUID, List<QuoteMapper.WarehouseStockInfo>> stockByProduct = quote
                .getLines().stream().map(QuoteLine::getProductId).distinct()
                .collect(Collectors.toMap(productId -> productId,
                        this::fetchStockForProduct));
        Map<UUID, String> baseUnits = quote.getLines().stream()
                .map(QuoteLine::getProductId).distinct()
                .map(productId -> products.findProduct(productId)
                        .map(product -> Map.entry(productId,
                                product.baseUnit()))
                        .orElse(null))
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toMap(Map.Entry::getKey,
                        Map.Entry::getValue));

        return QuoteMapper.toDetailResponse(quote, stockByProduct, baseUnits);
    }

    private List<QuoteMapper.WarehouseStockInfo> fetchStockForProduct(
            UUID productId) {
        return warehouses.findStockByProductId(productId).stream()
                .map(stock -> new QuoteMapper.WarehouseStockInfo(
                        stock.warehouseId(), stock.warehouseName(),
                        stock.available()))
                .toList();
    }
}
