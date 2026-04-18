package com.uzcarshare.carservice.infrastructure.client;

import java.util.UUID;

public interface OwnerValidationClient {

    void validateOwnerReference(UUID ownerId);
}
