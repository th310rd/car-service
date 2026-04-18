package com.uzcarshare.carservice.api.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record UpdateDailyRateRequest(
        @NotNull @DecimalMin(value = "0.01") BigDecimal dailyRateAmount,
        @NotBlank @Size(min = 3, max = 3) String dailyRateCurrency
) {
}
