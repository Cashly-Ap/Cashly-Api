package com.cashly.cashly_api.procurement.purchases.application.ports.out;

import java.util.Optional;
import java.util.UUID;

public interface PurchaseProductGateway {
    Optional<Entry> findById(UUID id);
    record Entry(UUID id, String code, String name, String baseUnit,
            boolean sellByLot, String lotType, Integer unitsPerLot) {
        public Entry(UUID id, String code, String name) {
            this(id, code, name, "UNIT", false, null, null);
        }
    }
}