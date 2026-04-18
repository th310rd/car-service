package com.uzcarshare.carservice.api.response;

import java.util.UUID;

public record AvailabilityCheckResponse(
        UUID carId,
        boolean available,
        String blockingReason
) {
}
