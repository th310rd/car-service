package com.uzcarshare.carservice.domain.entity;

import com.uzcarshare.carservice.domain.enums.CarRuleType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(
        name = "car_rules",
        indexes = {
                @Index(name = "idx_car_rules_car_id", columnList = "carId"),
                @Index(name = "idx_car_rules_car_id_active", columnList = "carId,isActive")
        }
)
public class CarRule extends AbstractMutableAuditableEntity {

    @Column(nullable = false)
    private UUID carId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private CarRuleType ruleType;

    @Column(nullable = false)
    private boolean isActive;

    private Integer minDriverExperienceYears;

    private Integer minimumDriverAge;

    @Column(length = 100)
    private String allowedCity;

    private Boolean requiresVerifiedIdentity;

    @Column(length = 500)
    private String notes;

    public UUID getCarId() {
        return carId;
    }

    public void setCarId(UUID carId) {
        this.carId = carId;
    }

    public CarRuleType getRuleType() {
        return ruleType;
    }

    public void setRuleType(CarRuleType ruleType) {
        this.ruleType = ruleType;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public Integer getMinDriverExperienceYears() {
        return minDriverExperienceYears;
    }

    public void setMinDriverExperienceYears(Integer minDriverExperienceYears) {
        this.minDriverExperienceYears = minDriverExperienceYears;
    }

    public Integer getMinimumDriverAge() {
        return minimumDriverAge;
    }

    public void setMinimumDriverAge(Integer minimumDriverAge) {
        this.minimumDriverAge = minimumDriverAge;
    }

    public String getAllowedCity() {
        return allowedCity;
    }

    public void setAllowedCity(String allowedCity) {
        this.allowedCity = allowedCity;
    }

    public Boolean getRequiresVerifiedIdentity() {
        return requiresVerifiedIdentity;
    }

    public void setRequiresVerifiedIdentity(Boolean requiresVerifiedIdentity) {
        this.requiresVerifiedIdentity = requiresVerifiedIdentity;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
