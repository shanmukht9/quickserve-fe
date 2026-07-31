package com.quickserve.domain.port;

import com.quickserve.domain.entity.ServiceAvailability;

import java.util.List;

public interface ServiceAvailabilityPort {

    List<ServiceAvailability> getByPincode(String pincode);
}