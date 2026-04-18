package com.uzcarshare.carservice.infrastructure.client;

import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class NoOpOwnerValidationClient implements OwnerValidationClient {

    @Override
    public void validateOwnerReference(UUID ownerId) {
        // Intentionally a no-op for the graduation-project phase.
        // A real User Service integration can replace this adapter later.
    }
}
