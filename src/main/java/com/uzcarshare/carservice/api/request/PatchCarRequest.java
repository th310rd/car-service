package com.uzcarshare.carservice.api.request;

import com.uzcarshare.carservice.domain.enums.CarStatus;
import com.uzcarshare.carservice.domain.enums.FuelType;
import com.uzcarshare.carservice.domain.enums.TransmissionType;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PatchCarRequest(
        @Pattern(regexp = ".*\\S.*", message = "city must not be blank")
        @Size(max = 100)
        String city,
        @Pattern(regexp = ".*\\S.*", message = "color must not be blank")
        @Size(max = 50)
        String color,
        TransmissionType transmissionType,
        FuelType fuelType,
        @Positive Integer seatCount,
        LocalDate technicalInspectionExpiryDate,
        LocalDate insuranceExpiryDate,
        CarStatus status
) {
}
