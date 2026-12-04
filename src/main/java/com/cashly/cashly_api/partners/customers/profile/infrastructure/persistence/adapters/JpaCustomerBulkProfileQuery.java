package com.cashly.cashly_api.partners.customers.profile.infrastructure.persistence.adapters;

import com.cashly.cashly_api.partners.customers.profile.application.ports.in.CustomerBulkProfile;
import com.cashly.cashly_api.partners.customers.profile.application.ports.in.CustomerBulkProfileQuery;
import com.cashly.cashly_api.partners.customers.profile.infrastructure.persistence.repositories.SpringDataCustomerRepository;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class JpaCustomerBulkProfileQuery implements CustomerBulkProfileQuery {

    private final SpringDataCustomerRepository repository;

    public JpaCustomerBulkProfileQuery(
            SpringDataCustomerRepository repository) {
        this.repository = repository;
    }

    @Override
    public Map<UUID, CustomerBulkProfile> findByIds(
            Collection<UUID> customerIds) {
        if (customerIds == null || customerIds.isEmpty()) {
            return Map.of();
        }
        return repository.findBulkProfilesByIds(customerIds).stream()
                .collect(Collectors.toMap(CustomerBulkProfile::id,
                        Function.identity()));
    }
}
