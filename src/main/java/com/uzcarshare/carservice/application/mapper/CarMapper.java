package com.uzcarshare.carservice.application.mapper;

import com.uzcarshare.carservice.api.request.CreateCarRequest;
import com.uzcarshare.carservice.api.request.PatchCarRequest;
import com.uzcarshare.carservice.api.request.UpdateDailyRateRequest;
import com.uzcarshare.carservice.api.response.ActiveCarRuleResponse;
import com.uzcarshare.carservice.api.response.CarResponse;
import com.uzcarshare.carservice.api.response.CarValidationSnapshotResponse;
import com.uzcarshare.carservice.domain.entity.Car;
import com.uzcarshare.carservice.domain.enums.CarStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CarMapper {

    public Car toNewEntity(CreateCarRequest request, CarStatus status, String actor, Instant now) {
        Car car = new Car();
        car.setId(UUID.randomUUID());
        car.setOwnerId(request.ownerId());
        car.setBrand(request.brand().trim());
        car.setModel(request.model().trim());
        car.setYear(request.year());
        car.setPlateNumber(normalizePlateNumber(request.plateNumber()));
        car.setCity(request.city().trim());
        car.setColor(request.color() == null ? null : request.color().trim());
        car.setTransmissionType(request.transmissionType());
        car.setFuelType(request.fuelType());
        car.setSeatCount(request.seatCount());
        car.setDailyRateAmount(request.dailyRateAmount());
        car.setDailyRateCurrency(normalizeCurrency(request.dailyRateCurrency()));
        car.setTechnicalInspectionExpiryDate(request.technicalInspectionExpiryDate());
        car.setInsuranceExpiryDate(request.insuranceExpiryDate());
        car.setStatus(status);
        car.markCreated(now, actor);
        return car;
    }

    public void applyPatch(Car car, PatchCarRequest request, String actor, Instant now) {
        if (request.city() != null) {
            car.setCity(request.city().trim());
        }
        if (request.color() != null) {
            car.setColor(request.color().trim());
        }
        if (request.transmissionType() != null) {
            car.setTransmissionType(request.transmissionType());
        }
        if (request.fuelType() != null) {
            car.setFuelType(request.fuelType());
        }
        if (request.seatCount() != null) {
            car.setSeatCount(request.seatCount());
        }
        if (request.technicalInspectionExpiryDate() != null) {
            car.setTechnicalInspectionExpiryDate(request.technicalInspectionExpiryDate());
        }
        if (request.insuranceExpiryDate() != null) {
            car.setInsuranceExpiryDate(request.insuranceExpiryDate());
        }
        if (request.status() != null) {
            car.setStatus(request.status());
        }
        car.markUpdated(now, actor);
    }

    public void applyDailyRateUpdate(Car car, UpdateDailyRateRequest request, String actor, Instant now) {
        car.setDailyRateAmount(request.dailyRateAmount());
        car.setDailyRateCurrency(normalizeCurrency(request.dailyRateCurrency()));
        car.markUpdated(now, actor);
    }

    public CarResponse toResponse(Car car, List<ActiveCarRuleResponse> activeRules) {
        return new CarResponse(
                car.getId(),
                car.getOwnerId(),
                car.getBrand(),
                car.getModel(),
                car.getYear(),
                car.getPlateNumber(),
                car.getCity(),
                car.getColor(),
                car.getTransmissionType(),
                car.getFuelType(),
                car.getSeatCount(),
                car.getDailyRateAmount(),
                car.getDailyRateCurrency(),
                car.getTechnicalInspectionExpiryDate(),
                car.getInsuranceExpiryDate(),
                car.getStatus(),
                activeRules,
                car.getCreatedAt(),
                car.getCreatedBy(),
                car.getUpdatedAt(),
                car.getUpdatedBy(),
                car.getVersion()
        );
    }

    public CarValidationSnapshotResponse toValidationSnapshot(Car car, List<ActiveCarRuleResponse> activeRules) {
        return new CarValidationSnapshotResponse(
                car.getId(),
                car.getOwnerId(),
                car.getStatus(),
                car.getCity(),
                car.getDailyRateAmount(),
                car.getDailyRateCurrency(),
                car.getTechnicalInspectionExpiryDate(),
                car.getInsuranceExpiryDate(),
                activeRules
        );
    }

    public String normalizePlateNumber(String plateNumber) {
        return plateNumber.trim().toUpperCase();
    }

    public String normalizeCurrency(String currency) {
        return currency.trim().toUpperCase();
    }
}
