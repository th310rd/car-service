package com.uzcarshare.carservice.domain.entity;

import com.uzcarshare.carservice.domain.enums.AvailabilityBlockType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "car_availability_blocks",
        indexes = {
                @Index(name = "idx_car_availability_blocks_car_id", columnList = "carId"),
                @Index(name = "idx_car_availability_blocks_car_id_dates", columnList = "carId,startDate,endDate")
        }
)
public class CarAvailabilityBlock extends AbstractMutableAuditableEntity {

    @Column(nullable = false)
    private UUID carId;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private AvailabilityBlockType blockType;

    @Column(length = 255)
    private String reason;

    @Column(length = 100)
    private String externalReference;

    public UUID getCarId() {
        return carId;
    }

    public void setCarId(UUID carId) {
        this.carId = carId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public AvailabilityBlockType getBlockType() {
        return blockType;
    }

    public void setBlockType(AvailabilityBlockType blockType) {
        this.blockType = blockType;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getExternalReference() {
        return externalReference;
    }

    public void setExternalReference(String externalReference) {
        this.externalReference = externalReference;
    }
}
