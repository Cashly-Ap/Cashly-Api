package com.cashly.cashly_api.catalog.products.domain.valueobjects;

import java.util.UUID;

public record ProductSummary(UUID id, String code, String name) {
}
