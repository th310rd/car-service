package com.uzcarshare.carservice.api.response;

import com.uzcarshare.carservice.domain.enums.CarRuleType;
import java.util.UUID;

public record ActiveCarRuleResponse(
        UUID id,
        CarRuleType ruleType,
        Integer minDriverExperienceYears,
        Integer minimumDriverAge,
        String allowedCity,
        Boolean requiresVerifiedIdentity,
        String notes
) {
}
