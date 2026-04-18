package com.uzcarshare.carservice.application.service;

import com.uzcarshare.carservice.api.request.CreateCarRuleRequest;
import com.uzcarshare.carservice.api.request.ReplaceCarRulesRequest;
import com.uzcarshare.carservice.api.response.ActiveCarRuleResponse;
import com.uzcarshare.carservice.api.response.CarRuleResponse;
import com.uzcarshare.carservice.application.mapper.CarRuleMapper;
import com.uzcarshare.carservice.domain.entity.CarRule;
import com.uzcarshare.carservice.domain.enums.CarRuleType;
import com.uzcarshare.carservice.domain.repository.CarRuleRepository;
import com.uzcarshare.carservice.infrastructure.exception.BusinessValidationException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarRuleService {

    private static final String SYSTEM_ACTOR = "system";

    private final CarRuleRepository carRuleRepository;
    private final CarRuleMapper carRuleMapper;
    private final CarQueryService carQueryService;

    public CarRuleService(
            CarRuleRepository carRuleRepository,
            CarRuleMapper carRuleMapper,
            CarQueryService carQueryService
    ) {
        this.carRuleRepository = carRuleRepository;
        this.carRuleMapper = carRuleMapper;
        this.carQueryService = carQueryService;
    }

    @Transactional
    public CarRuleResponse addCarRule(UUID carId, CreateCarRuleRequest request) {
        carQueryService.getCarOrThrow(carId);
        validateRuleRequest(request);

        CarRule carRule = carRuleMapper.toNewEntity(carId, request, SYSTEM_ACTOR, Instant.now());
        carRuleRepository.save(carRule);
        return carRuleMapper.toResponse(carRule);
    }

    @Transactional
    public List<CarRuleResponse> replaceCarRules(UUID carId, ReplaceCarRulesRequest request) {
        carQueryService.getCarOrThrow(carId);
        request.rules().forEach(this::validateRuleRequest);

        Instant now = Instant.now();
        List<CarRule> existingActiveRules = carRuleRepository.findAllByCarIdAndIsActiveTrueOrderByCreatedAtAsc(carId);
        existingActiveRules.forEach(rule -> carRuleMapper.deactivate(rule, SYSTEM_ACTOR, now));
        carRuleRepository.saveAll(existingActiveRules);

        List<CarRule> replacementRules = request.rules().stream()
                .map(ruleRequest -> carRuleMapper.toNewEntity(carId, ruleRequest, SYSTEM_ACTOR, now))
                .toList();
        carRuleRepository.saveAll(replacementRules);
        return getAllCarRules(carId);
    }

    @Transactional(readOnly = true)
    public List<CarRuleResponse> getAllCarRules(UUID carId) {
        carQueryService.getCarOrThrow(carId);
        return carRuleRepository.findAllByCarIdOrderByCreatedAtAsc(carId).stream()
                .map(carRuleMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ActiveCarRuleResponse> getActiveCarRules(UUID carId) {
        carQueryService.getCarOrThrow(carId);
        return carQueryService.getActiveRuleResponses(carId);
    }

    private void validateRuleRequest(CreateCarRuleRequest request) {
        switch (request.ruleType()) {
            case MIN_DRIVER_EXPERIENCE_YEARS -> validateDriverExperienceRule(request);
            case MIN_AGE -> validateMinimumAgeRule(request);
            case CITY_ONLY -> validateCityOnlyRule(request);
            case REQUIRES_VERIFIED_PROFILE -> validateRequiresVerifiedProfileRule(request);
            case NO_BORDER_CROSSING -> validateNoBorderCrossingRule(request);
        }
    }

    private void validateDriverExperienceRule(CreateCarRuleRequest request) {
        if (request.minDriverExperienceYears() == null || request.minDriverExperienceYears() < 0) {
            throw new BusinessValidationException("MIN_DRIVER_EXPERIENCE_YEARS requires a non-negative minDriverExperienceYears");
        }
        assertNull(request.minimumDriverAge(), "minimumDriverAge");
        assertBlank(request.allowedCity(), "allowedCity");
        assertNull(request.requiresVerifiedIdentity(), "requiresVerifiedIdentity");
    }

    private void validateMinimumAgeRule(CreateCarRuleRequest request) {
        if (request.minimumDriverAge() == null || request.minimumDriverAge() < 18) {
            throw new BusinessValidationException("MIN_AGE requires minimumDriverAge to be at least 18");
        }
        assertNull(request.minDriverExperienceYears(), "minDriverExperienceYears");
        assertBlank(request.allowedCity(), "allowedCity");
        assertNull(request.requiresVerifiedIdentity(), "requiresVerifiedIdentity");
    }

    private void validateCityOnlyRule(CreateCarRuleRequest request) {
        if (request.allowedCity() == null || request.allowedCity().isBlank()) {
            throw new BusinessValidationException("CITY_ONLY requires allowedCity");
        }
        assertNull(request.minDriverExperienceYears(), "minDriverExperienceYears");
        assertNull(request.minimumDriverAge(), "minimumDriverAge");
        assertNull(request.requiresVerifiedIdentity(), "requiresVerifiedIdentity");
    }

    private void validateRequiresVerifiedProfileRule(CreateCarRuleRequest request) {
        if (request.requiresVerifiedIdentity() == null || !request.requiresVerifiedIdentity()) {
            throw new BusinessValidationException("REQUIRES_VERIFIED_PROFILE requires requiresVerifiedIdentity=true");
        }
        assertNull(request.minDriverExperienceYears(), "minDriverExperienceYears");
        assertNull(request.minimumDriverAge(), "minimumDriverAge");
        assertBlank(request.allowedCity(), "allowedCity");
    }

    private void validateNoBorderCrossingRule(CreateCarRuleRequest request) {
        assertNull(request.minDriverExperienceYears(), "minDriverExperienceYears");
        assertNull(request.minimumDriverAge(), "minimumDriverAge");
        assertBlank(request.allowedCity(), "allowedCity");
        assertNull(request.requiresVerifiedIdentity(), "requiresVerifiedIdentity");
    }

    private void assertNull(Object value, String fieldName) {
        if (value != null) {
            throw new BusinessValidationException(fieldName + " must not be provided for this rule type");
        }
    }

    private void assertBlank(String value, String fieldName) {
        if (value != null && !value.isBlank()) {
            throw new BusinessValidationException(fieldName + " must not be provided for this rule type");
        }
    }
}
