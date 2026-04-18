package com.uzcarshare.carservice.application.service;

import com.uzcarshare.carservice.api.request.CreateAvailabilityBlockRequest;
import com.uzcarshare.carservice.api.response.AvailabilityBlockResponse;
import com.uzcarshare.carservice.api.response.AvailabilityCheckResponse;
import com.uzcarshare.carservice.application.mapper.CarAvailabilityMapper;
import com.uzcarshare.carservice.domain.entity.Car;
import com.uzcarshare.carservice.domain.entity.CarAvailabilityBlock;
import com.uzcarshare.carservice.domain.enums.CarStatus;
import com.uzcarshare.carservice.domain.repository.CarAvailabilityBlockRepository;
import com.uzcarshare.carservice.infrastructure.exception.BusinessValidationException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarAvailabilityService {

    private static final String SYSTEM_ACTOR = "system";

    private final CarAvailabilityBlockRepository carAvailabilityBlockRepository;
    private final CarAvailabilityMapper carAvailabilityMapper;
    private final CarQueryService carQueryService;

    public CarAvailabilityService(
            CarAvailabilityBlockRepository carAvailabilityBlockRepository,
            CarAvailabilityMapper carAvailabilityMapper,
            CarQueryService carQueryService
    ) {
        this.carAvailabilityBlockRepository = carAvailabilityBlockRepository;
        this.carAvailabilityMapper = carAvailabilityMapper;
        this.carQueryService = carQueryService;
    }

    @Transactional
    public AvailabilityBlockResponse addAvailabilityBlock(UUID carId, CreateAvailabilityBlockRequest request) {
        carQueryService.getCarOrThrow(carId);
        validateDateRange(request.startDate(), request.endDate());
        validateNoOverlap(carId, request.startDate(), request.endDate());

        CarAvailabilityBlock block = carAvailabilityMapper.toNewEntity(carId, request, SYSTEM_ACTOR, Instant.now());
        carAvailabilityBlockRepository.save(block);
        return carAvailabilityMapper.toResponse(block);
    }

    @Transactional(readOnly = true)
    public List<AvailabilityBlockResponse> getAvailabilityBlocks(UUID carId) {
        carQueryService.getCarOrThrow(carId);
        return carAvailabilityBlockRepository.findAllByCarIdOrderByStartDateAscCreatedAtAsc(carId).stream()
                .map(carAvailabilityMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AvailabilityCheckResponse checkAvailability(UUID carId, LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        Car car = carQueryService.getCarOrThrow(carId);

        if (!isOperationallyAvailable(car)) {
            return carAvailabilityMapper.toAvailabilityCheckResponse(carId, false, "CAR_NOT_OPERATIONALLY_ACTIVE");
        }

        List<CarAvailabilityBlock> overlappingBlocks =
                carAvailabilityBlockRepository.findAllByCarIdAndEndDateGreaterThanEqualAndStartDateLessThanEqual(carId, startDate, endDate);
        if (!overlappingBlocks.isEmpty()) {
            String blockingReason = "BLOCKED_BY_" + overlappingBlocks.getFirst().getBlockType().name();
            return carAvailabilityMapper.toAvailabilityCheckResponse(carId, false, blockingReason);
        }

        return carAvailabilityMapper.toAvailabilityCheckResponse(carId, true, null);
    }

    void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            throw new BusinessValidationException("Availability block must satisfy startDate <= endDate");
        }
    }

    void validateNoOverlap(UUID carId, LocalDate startDate, LocalDate endDate) {
        List<CarAvailabilityBlock> overlappingBlocks =
                carAvailabilityBlockRepository.findAllByCarIdAndEndDateGreaterThanEqualAndStartDateLessThanEqual(carId, startDate, endDate);
        if (!overlappingBlocks.isEmpty()) {
            throw new BusinessValidationException("Availability blocks for the same car must not overlap");
        }
    }

    boolean isOperationallyAvailable(Car car) {
        LocalDate today = LocalDate.now();
        return car.getStatus() == CarStatus.ACTIVE
                && !car.getTechnicalInspectionExpiryDate().isBefore(today)
                && !car.getInsuranceExpiryDate().isBefore(today);
    }
}
