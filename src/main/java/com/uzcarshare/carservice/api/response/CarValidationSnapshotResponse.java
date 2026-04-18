package com.uzcarshare.carservice.api.response;

import com.uzcarshare.carservice.domain.enums.CarStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CarValidationSnapshotResponse(
        UUID carId,
        UUID ownerId,
        CarStatus status,
        String city,
        BigDecimal dailyRateAmount,
        String dailyRateCurrency,
        LocalDate technicalInspectionExpiryDate,
        LocalDate insuranceExpiryDate,
        List<ActiveCarRuleResponse> activeRules
) {
}
