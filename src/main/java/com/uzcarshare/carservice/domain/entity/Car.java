package com.uzcarshare.carservice.domain.entity;

import com.uzcarshare.carservice.domain.enums.CarStatus;
import com.uzcarshare.carservice.domain.enums.FuelType;
import com.uzcarshare.carservice.domain.enums.TransmissionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "cars",
        indexes = {
                @Index(name = "idx_cars_owner_id", columnList = "ownerId"),
                @Index(name = "idx_cars_status", columnList = "status")
        }
)
public class Car extends AbstractMutableAuditableEntity {

    @Column(nullable = false)
    private UUID ownerId;

    @Column(nullable = false, length = 100)
    private String brand;

    @Column(nullable = false, length = 100)
    private String model;

    @Column(nullable = false)
    private Integer year;

    @Column(nullable = false, length = 32, unique = true)
    private String plateNumber;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(length = 50)
    private String color;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransmissionType transmissionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private FuelType fuelType;

    @Column(nullable = false)
    private Integer seatCount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal dailyRateAmount;

    @Column(nullable = false, length = 3)
    private String dailyRateCurrency;

    @Column(nullable = false)
    private LocalDate technicalInspectionExpiryDate;

    @Column(nullable = false)
    private LocalDate insuranceExpiryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CarStatus status;

    public UUID getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(UUID ownerId) {
        this.ownerId = ownerId;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public TransmissionType getTransmissionType() {
        return transmissionType;
    }

    public void setTransmissionType(TransmissionType transmissionType) {
        this.transmissionType = transmissionType;
    }

    public FuelType getFuelType() {
        return fuelType;
    }

    public void setFuelType(FuelType fuelType) {
        this.fuelType = fuelType;
    }

    public Integer getSeatCount() {
        return seatCount;
    }

    public void setSeatCount(Integer seatCount) {
        this.seatCount = seatCount;
    }

    public BigDecimal getDailyRateAmount() {
        return dailyRateAmount;
    }

    public void setDailyRateAmount(BigDecimal dailyRateAmount) {
        this.dailyRateAmount = dailyRateAmount;
    }

    public String getDailyRateCurrency() {
        return dailyRateCurrency;
    }

    public void setDailyRateCurrency(String dailyRateCurrency) {
        this.dailyRateCurrency = dailyRateCurrency;
    }

    public LocalDate getTechnicalInspectionExpiryDate() {
        return technicalInspectionExpiryDate;
    }

    public void setTechnicalInspectionExpiryDate(LocalDate technicalInspectionExpiryDate) {
        this.technicalInspectionExpiryDate = technicalInspectionExpiryDate;
    }

    public LocalDate getInsuranceExpiryDate() {
        return insuranceExpiryDate;
    }

    public void setInsuranceExpiryDate(LocalDate insuranceExpiryDate) {
        this.insuranceExpiryDate = insuranceExpiryDate;
    }

    public CarStatus getStatus() {
        return status;
    }

    public void setStatus(CarStatus status) {
        this.status = status;
    }
}
