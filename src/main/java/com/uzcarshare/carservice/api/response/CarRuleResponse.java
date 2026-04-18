package com.uzcarshare.carservice.api.response;

import com.uzcarshare.carservice.domain.enums.CarRuleType;
import java.time.Instant;
import java.util.UUID;

public record CarRuleResponse(
        UUID id,
        UUID carId,
        CarRuleType ruleType,
        boolean isActive,
        Integer minDriverExperienceYears,
        Integer minimumDriverAge,
        String allowedCity,
        Boolean requiresVerifiedIdentity,
        String notes,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy,
        long version
) {
}
