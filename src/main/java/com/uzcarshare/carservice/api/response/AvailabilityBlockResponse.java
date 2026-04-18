package com.uzcarshare.carservice.api.response;

import com.uzcarshare.carservice.domain.enums.AvailabilityBlockType;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AvailabilityBlockResponse(
        UUID id,
        UUID carId,
        LocalDate startDate,
        LocalDate endDate,
        AvailabilityBlockType blockType,
        String reason,
        String externalReference,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy,
        long version
) {
}
