package com.quickserve.domain.port;

import com.quickserve.domain.entity.EndUser;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository port (output port) for EndUser persistence.
 *
 * Defined in the domain layer so that use-cases depend only on this
 * abstraction; the actual JPA implementation lives in infrastructure.
 */
public interface EndUserRepository {

    /** Persist a new or updated EndUser. Returns the saved entity. */
    EndUser save(EndUser endUser);

    /** Look up a user by their mobile number. */
    Optional<EndUser> findByMobileNumber(String mobileNumber);

    /** Look up a user by their UUID. */
    Optional<EndUser> findById(UUID id);
}