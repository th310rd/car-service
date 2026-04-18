package com.uzcarshare.carservice.application.mapper;

import com.uzcarshare.carservice.api.request.CreateCarRuleRequest;
import com.uzcarshare.carservice.api.response.ActiveCarRuleResponse;
import com.uzcarshare.carservice.api.response.CarRuleResponse;
import com.uzcarshare.carservice.domain.entity.CarRule;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CarRuleMapper {

    public CarRule toNewEntity(UUID carId, CreateCarRuleRequest request, String actor, Instant now) {
        CarRule carRule = new CarRule();
        carRule.setId(UUID.randomUUID());
        carRule.setCarId(carId);
        apply(carRule, request);
        carRule.markCreated(now, actor);
        return carRule;
    }

    public void deactivate(CarRule carRule, String actor, Instant now) {
        carRule.setActive(false);
        carRule.markUpdated(now, actor);
    }

    public CarRuleResponse toResponse(CarRule carRule) {
        return new CarRuleResponse(
                carRule.getId(),
                carRule.getCarId(),
                carRule.getRuleType(),
                carRule.isActive(),
                carRule.getMinDriverExperienceYears(),
                carRule.getMinimumDriverAge(),
                carRule.getAllowedCity(),
                carRule.getRequiresVerifiedIdentity(),
                carRule.getNotes(),
                carRule.getCreatedAt(),
                carRule.getCreatedBy(),
                carRule.getUpdatedAt(),
                carRule.getUpdatedBy(),
                carRule.getVersion()
        );
    }

    public ActiveCarRuleResponse toActiveResponse(CarRule carRule) {
        return new ActiveCarRuleResponse(
                carRule.getId(),
                carRule.getRuleType(),
                carRule.getMinDriverExperienceYears(),
                carRule.getMinimumDriverAge(),
                carRule.getAllowedCity(),
                carRule.getRequiresVerifiedIdentity(),
                carRule.getNotes()
        );
    }

    private void apply(CarRule carRule, CreateCarRuleRequest request) {
        carRule.setRuleType(request.ruleType());
        carRule.setActive(request.isActive() == null || request.isActive());
        carRule.setMinDriverExperienceYears(request.minDriverExperienceYears());
        carRule.setMinimumDriverAge(request.minimumDriverAge());
        carRule.setAllowedCity(request.allowedCity() == null ? null : request.allowedCity().trim());
        carRule.setRequiresVerifiedIdentity(request.requiresVerifiedIdentity());
        carRule.setNotes(request.notes() == null ? null : request.notes().trim());
    }
}
