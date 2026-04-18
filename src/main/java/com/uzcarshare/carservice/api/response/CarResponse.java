package com.uzcarshare.carservice.api.response;

import com.uzcarshare.carservice.domain.enums.CarStatus;
import com.uzcarshare.carservice.domain.enums.FuelType;
import com.uzcarshare.carservice.domain.enums.TransmissionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CarResponse(
        UUID id,
        UUID ownerId,
        String brand,
        String model,
        Integer year,
        String plateNumber,
        String city,
        String color,
        TransmissionType transmissionType,
        FuelType fuelType,
        Integer seatCount,
        BigDecimal dailyRateAmount,
        String dailyRateCurrency,
        LocalDate technicalInspectionExpiryDate,
        LocalDate insuranceExpiryDate,
        CarStatus status,
        List<ActiveCarRuleResponse> activeRules,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy,
        long version
) {
}
