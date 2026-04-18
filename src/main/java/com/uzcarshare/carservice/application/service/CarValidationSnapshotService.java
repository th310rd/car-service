package com.uzcarshare.carservice.application.service;

import com.uzcarshare.carservice.api.response.CarValidationSnapshotResponse;
import com.uzcarshare.carservice.application.mapper.CarMapper;
import com.uzcarshare.carservice.domain.entity.Car;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarValidationSnapshotService {

    private final CarQueryService carQueryService;
    private final CarMapper carMapper;

    public CarValidationSnapshotService(CarQueryService carQueryService, CarMapper carMapper) {
        this.carQueryService = carQueryService;
        this.carMapper = carMapper;
    }

    @Transactional(readOnly = true)
    public CarValidationSnapshotResponse getValidationSnapshot(UUID carId) {
        Car car = carQueryService.getCarOrThrow(carId);
        return carMapper.toValidationSnapshot(car, carQueryService.getActiveRuleResponses(carId));
    }
}
