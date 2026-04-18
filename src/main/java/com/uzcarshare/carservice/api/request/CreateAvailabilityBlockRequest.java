package com.uzcarshare.carservice.api.request;

import com.uzcarshare.carservice.domain.enums.AvailabilityBlockType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateAvailabilityBlockRequest(
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotNull AvailabilityBlockType blockType,
        @Size(max = 255) String reason,
        @Size(max = 100) String externalReference
) {
}
