package com.cashly.cashly_api.partners.customers.profile.application.ports.in;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface CustomerBulkProfileQuery {
    Map<UUID, CustomerBulkProfile> findByIds(Collection<UUID> customerIds);
}
