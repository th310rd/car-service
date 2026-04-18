package com.uzcarshare.carservice.application.service;

import com.uzcarshare.carservice.api.request.CreateCarRequest;
import com.uzcarshare.carservice.api.response.CarResponse;
import com.uzcarshare.carservice.application.mapper.CarMapper;
import com.uzcarshare.carservice.domain.entity.Car;
import com.uzcarshare.carservice.domain.enums.CarStatus;
import com.uzcarshare.carservice.domain.repository.CarRepository;
import com.uzcarshare.carservice.infrastructure.client.OwnerValidationClient;
import com.uzcarshare.carservice.infrastructure.exception.BusinessValidationException;
import com.uzcarshare.carservice.infrastructure.exception.CarConflictException;
import java.time.Instant;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarRegistrationService {

    private static final int MIN_VALID_YEAR = 1980;
    private static final int YEAR_OFFSET_ALLOWANCE = 1;
    private static final String SYSTEM_ACTOR = "system";

    private final CarRepository carRepository;
    private final CarMapper carMapper;
    private final CarQueryService carQueryService;
    private final OwnerValidationClient ownerValidationClient;

    public CarRegistrationService(
            CarRepository carRepository,
            CarMapper carMapper,
            CarQueryService carQueryService,
            OwnerValidationClient ownerValidationClient
    ) {
        this.carRepository = carRepository;
        this.carMapper = carMapper;
        this.carQueryService = carQueryService;
        this.ownerValidationClient = ownerValidationClient;
    }

    @Transactional
    public CarResponse registerCar(CreateCarRequest request) {
        ownerValidationClient.validateOwnerReference(request.ownerId());
        validatePlateUniqueness(request.plateNumber(), null);
        validateYear(request.year());
        validateOperationalFields(request.seatCount(), request.dailyRateAmount(), request.dailyRateCurrency());

        CarStatus targetStatus = request.status() == null ? CarStatus.DRAFT : request.status();
        validateOperationalDocumentState(targetStatus, request.technicalInspectionExpiryDate(), request.insuranceExpiryDate());

        Car car = carMapper.toNewEntity(request, targetStatus, SYSTEM_ACTOR, Instant.now());
        carRepository.save(car);
        return carQueryService.getCarById(car.getId());
    }

    void validatePlateUniqueness(String plateNumber, java.util.UUID excludedCarId) {
        String normalizedPlateNumber = carMapper.normalizePlateNumber(plateNumber);
        boolean exists = excludedCarId == null
                ? carRepository.existsByPlateNumberIgnoreCase(normalizedPlateNumber)
                : carRepository.existsByPlateNumberIgnoreCaseAndIdNot(normalizedPlateNumber, excludedCarId);
        if (exists) {
            throw new CarConflictException("A car with the same plate number already exists");
        }
    }

    void validateYear(Integer year) {
        int currentYearUpperBound = LocalDate.now().getYear() + YEAR_OFFSET_ALLOWANCE;
        if (year == null || year < MIN_VALID_YEAR || year > currentYearUpperBound) {
            throw new BusinessValidationException("Car year must be between " + MIN_VALID_YEAR + " and " + currentYearUpperBound);
        }
    }

    void validateOperationalFields(Integer seatCount, java.math.BigDecimal dailyRateAmount, String dailyRateCurrency) {
        if (seatCount == null || seatCount <= 0) {
            throw new BusinessValidationException("seatCount must be positive");
        }
        if (dailyRateAmount == null || dailyRateAmount.signum() <= 0) {
            throw new BusinessValidationException("dailyRateAmount must be positive");
        }
        if (dailyRateCurrency == null || dailyRateCurrency.isBlank() || dailyRateCurrency.trim().length() != 3) {
            throw new BusinessValidationException("dailyRateCurrency must be a 3-letter ISO currency code");
        }
    }

    void validateOperationalDocumentState(CarStatus status, LocalDate technicalInspectionExpiryDate, LocalDate insuranceExpiryDate) {
        if (status == CarStatus.ACTIVE) {
            LocalDate today = LocalDate.now();
            if (technicalInspectionExpiryDate.isBefore(today)) {
                throw new BusinessValidationException("technicalInspectionExpiryDate must not be in the past when car is ACTIVE");
            }
            if (insuranceExpiryDate.isBefore(today)) {
                throw new BusinessValidationException("insuranceExpiryDate must not be in the past when car is ACTIVE");
            }
        }
    }
}
