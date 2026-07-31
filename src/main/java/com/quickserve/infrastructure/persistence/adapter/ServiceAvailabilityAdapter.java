package com.quickserve.infrastructure.persistence.adapter;

import com.quickserve.domain.entity.ServiceAvailability;
import com.quickserve.domain.port.ServiceAvailabilityPort;
import com.quickserve.infrastructure.persistence.jpa.ServiceAvailabilityJpaRepository;
import com.quickserve.infrastructure.persistence.mapper.ServiceAvailabilityMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ServiceAvailabilityAdapter implements ServiceAvailabilityPort {

    private final ServiceAvailabilityJpaRepository repository;

    // 🔥 Constructor Injection (manual, no Lombok)
    public ServiceAvailabilityAdapter(ServiceAvailabilityJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<ServiceAvailability> getByPincode(String pincode) {
        return repository.findByPincode(pincode)
                .stream()
                .map(ServiceAvailabilityMapper::toDomain)
                .toList();
    }
}