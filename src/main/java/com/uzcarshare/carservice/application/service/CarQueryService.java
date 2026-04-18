package com.uzcarshare.carservice.application.service;

import com.uzcarshare.carservice.api.response.ActiveCarRuleResponse;
import com.uzcarshare.carservice.api.response.CarResponse;
import com.uzcarshare.carservice.application.mapper.CarMapper;
import com.uzcarshare.carservice.application.mapper.CarRuleMapper;
import com.uzcarshare.carservice.domain.entity.Car;
import com.uzcarshare.carservice.domain.repository.CarRepository;
import com.uzcarshare.carservice.domain.repository.CarRuleRepository;
import com.uzcarshare.carservice.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarQueryService {

    private final CarRepository carRepository;
    private final CarRuleRepository carRuleRepository;
    private final CarMapper carMapper;
    private final CarRuleMapper carRuleMapper;

    public CarQueryService(
            CarRepository carRepository,
            CarRuleRepository carRuleRepository,
            CarMapper carMapper,
            CarRuleMapper carRuleMapper
    ) {
        this.carRepository = carRepository;
        this.carRuleRepository = carRuleRepository;
        this.carMapper = carMapper;
        this.carRuleMapper = carRuleMapper;
    }

    @Transactional(readOnly = true)
    public CarResponse getCarById(UUID carId) {
        Car car = getCarOrThrow(carId);
        return carMapper.toResponse(car, getActiveRuleResponses(carId));
    }

    @Transactional(readOnly = true)
    public List<CarResponse> getCarsByOwner(UUID ownerId) {
        return carRepository.findAllByOwnerIdOrderByCreatedAtDesc(ownerId).stream()
                .map(car -> carMapper.toResponse(car, getActiveRuleResponses(car.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public Car getCarOrThrow(UUID carId) {
        return carRepository.findById(carId)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found for id " + carId));
    }

    @Transactional(readOnly = true)
    public List<ActiveCarRuleResponse> getActiveRuleResponses(UUID carId) {
        return carRuleRepository.findAllByCarIdAndIsActiveTrueOrderByCreatedAtAsc(carId).stream()
                .map(carRuleMapper::toActiveResponse)
                .toList();
    }
}
