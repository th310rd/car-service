package com.uzcarshare.carservice.api.request;

import com.uzcarshare.carservice.domain.enums.CarRuleType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCarRuleRequest(
        @NotNull CarRuleType ruleType,
        Boolean isActive,
        Integer minDriverExperienceYears,
        Integer minimumDriverAge,
        @Size(max = 100) String allowedCity,
        Boolean requiresVerifiedIdentity,
        @Size(max = 500) String notes
) {
}
