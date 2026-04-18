package com.uzcarshare.carservice.application.service;

import com.uzcarshare.carservice.api.request.PatchCarRequest;
import com.uzcarshare.carservice.api.request.UpdateDailyRateRequest;
import com.uzcarshare.carservice.api.response.CarResponse;
import com.uzcarshare.carservice.application.mapper.CarMapper;
import com.uzcarshare.carservice.domain.entity.Car;
import com.uzcarshare.carservice.domain.enums.CarStatus;
import com.uzcarshare.carservice.domain.repository.CarRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarCommandService {

    private static final String SYSTEM_ACTOR = "system";

    private final CarRepository carRepository;
    private final CarMapper carMapper;
    private final CarRegistrationService carRegistrationService;
    private final CarQueryService carQueryService;

    public CarCommandService(
            CarRepository carRepository,
            CarMapper carMapper,
            CarRegistrationService carRegistrationService,
            CarQueryService carQueryService
    ) {
        this.carRepository = carRepository;
        this.carMapper = carMapper;
        this.carRegistrationService = carRegistrationService;
        this.carQueryService = carQueryService;
    }

    @Transactional
    public CarResponse patchCar(UUID carId, PatchCarRequest request) {
        Car car = carQueryService.getCarOrThrow(carId);
        if (request.seatCount() != null) {
            carRegistrationService.validateOperationalFields(request.seatCount(), car.getDailyRateAmount(), car.getDailyRateCurrency());
        }

        LocalDate technicalInspectionExpiryDate = request.technicalInspectionExpiryDate() == null
                ? car.getTechnicalInspectionExpiryDate()
                : request.technicalInspectionExpiryDate();
        LocalDate insuranceExpiryDate = request.insuranceExpiryDate() == null
                ? car.getInsuranceExpiryDate()
                : request.insuranceExpiryDate();
        CarStatus targetStatus = request.status() == null ? car.getStatus() : request.status();

        carRegistrationService.validateOperationalDocumentState(targetStatus, technicalInspectionExpiryDate, insuranceExpiryDate);

        carMapper.applyPatch(car, request, SYSTEM_ACTOR, Instant.now());
        carRepository.save(car);
        return carQueryService.getCarById(carId);
    }

    @Transactional
    public CarResponse updateDailyRate(UUID carId, UpdateDailyRateRequest request) {
        Car car = carQueryService.getCarOrThrow(carId);
        carRegistrationService.validateOperationalFields(car.getSeatCount(), request.dailyRateAmount(), request.dailyRateCurrency());
        carMapper.applyDailyRateUpdate(car, request, SYSTEM_ACTOR, Instant.now());
        carRepository.save(car);
        return carQueryService.getCarById(carId);
    }
}
