package com.uzcarshare.carservice.api.request;

import com.uzcarshare.carservice.domain.enums.CarStatus;
import com.uzcarshare.carservice.domain.enums.FuelType;
import com.uzcarshare.carservice.domain.enums.TransmissionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateCarRequest(
        @NotNull UUID ownerId,
        @NotBlank @Size(max = 100) String brand,
        @NotBlank @Size(max = 100) String model,
        @NotNull Integer year,
        @NotBlank @Size(max = 32) String plateNumber,
        @NotBlank @Size(max = 100) String city,
        @Size(max = 50) String color,
        @NotNull TransmissionType transmissionType,
        @NotNull FuelType fuelType,
        @NotNull @Positive Integer seatCount,
        @NotNull @DecimalMin(value = "0.01") BigDecimal dailyRateAmount,
        @NotBlank @Size(min = 3, max = 3) String dailyRateCurrency,
        @NotNull LocalDate technicalInspectionExpiryDate,
        @NotNull LocalDate insuranceExpiryDate,
        CarStatus status
) {
}
