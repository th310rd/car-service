package com.uzcarshare.carservice.api.controller;

import com.uzcarshare.carservice.api.request.CreateAvailabilityBlockRequest;
import com.uzcarshare.carservice.api.request.CreateCarRequest;
import com.uzcarshare.carservice.api.request.CreateCarRuleRequest;
import com.uzcarshare.carservice.api.request.PatchCarRequest;
import com.uzcarshare.carservice.api.request.ReplaceCarRulesRequest;
import com.uzcarshare.carservice.api.request.UpdateDailyRateRequest;
import com.uzcarshare.carservice.api.response.ActiveCarRuleResponse;
import com.uzcarshare.carservice.api.response.ApiResponse;
import com.uzcarshare.carservice.api.response.AvailabilityBlockResponse;
import com.uzcarshare.carservice.api.response.AvailabilityCheckResponse;
import com.uzcarshare.carservice.api.response.CarResponse;
import com.uzcarshare.carservice.api.response.CarRuleResponse;
import com.uzcarshare.carservice.api.response.CarValidationSnapshotResponse;
import com.uzcarshare.carservice.application.service.CarAvailabilityService;
import com.uzcarshare.carservice.application.service.CarCommandService;
import com.uzcarshare.carservice.application.service.CarQueryService;
import com.uzcarshare.carservice.application.service.CarRegistrationService;
import com.uzcarshare.carservice.application.service.CarRuleService;
import com.uzcarshare.carservice.application.service.CarValidationSnapshotService;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/cars")
public class CarController {

    private final CarRegistrationService carRegistrationService;
    private final CarCommandService carCommandService;
    private final CarQueryService carQueryService;
    private final CarRuleService carRuleService;
    private final CarAvailabilityService carAvailabilityService;
    private final CarValidationSnapshotService carValidationSnapshotService;

    public CarController(
            CarRegistrationService carRegistrationService,
            CarCommandService carCommandService,
            CarQueryService carQueryService,
            CarRuleService carRuleService,
            CarAvailabilityService carAvailabilityService,
            CarValidationSnapshotService carValidationSnapshotService
    ) {
        this.carRegistrationService = carRegistrationService;
        this.carCommandService = carCommandService;
        this.carQueryService = carQueryService;
        this.carRuleService = carRuleService;
        this.carAvailabilityService = carAvailabilityService;
        this.carValidationSnapshotService = carValidationSnapshotService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CarResponse>> registerCar(@Valid @RequestBody CreateCarRequest request) {
        CarResponse response = carRegistrationService.registerCar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{carId}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(ApiResponse.success(response));
    }

    @GetMapping("/{carId}")
    public ResponseEntity<ApiResponse<CarResponse>> getCarById(@PathVariable UUID carId) {
        return ResponseEntity.ok(ApiResponse.success(carQueryService.getCarById(carId)));
    }

    @GetMapping(params = "ownerId")
    public ResponseEntity<ApiResponse<List<CarResponse>>> getCarsByOwner(@RequestParam UUID ownerId) {
        return ResponseEntity.ok(ApiResponse.success(carQueryService.getCarsByOwner(ownerId)));
    }

    @PatchMapping("/{carId}")
    public ResponseEntity<ApiResponse<CarResponse>> patchCar(
            @PathVariable UUID carId,
            @Valid @RequestBody PatchCarRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(carCommandService.patchCar(carId, request)));
    }

    @PostMapping("/{carId}/daily-rate")
    public ResponseEntity<ApiResponse<CarResponse>> updateDailyRate(
            @PathVariable UUID carId,
            @Valid @RequestBody UpdateDailyRateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(carCommandService.updateDailyRate(carId, request)));
    }

    @PostMapping("/{carId}/rules")
    public ResponseEntity<ApiResponse<CarRuleResponse>> addCarRule(
            @PathVariable UUID carId,
            @Valid @RequestBody CreateCarRuleRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(carRuleService.addCarRule(carId, request)));
    }

    @PutMapping("/{carId}/rules")
    public ResponseEntity<ApiResponse<List<CarRuleResponse>>> replaceCarRules(
            @PathVariable UUID carId,
            @Valid @RequestBody ReplaceCarRulesRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(carRuleService.replaceCarRules(carId, request)));
    }

    @GetMapping("/{carId}/rules")
    public ResponseEntity<ApiResponse<List<CarRuleResponse>>> getAllCarRules(@PathVariable UUID carId) {
        return ResponseEntity.ok(ApiResponse.success(carRuleService.getAllCarRules(carId)));
    }

    @GetMapping("/{carId}/rules/active")
    public ResponseEntity<ApiResponse<List<ActiveCarRuleResponse>>> getActiveCarRules(@PathVariable UUID carId) {
        return ResponseEntity.ok(ApiResponse.success(carRuleService.getActiveCarRules(carId)));
    }

    @PostMapping("/{carId}/availability-blocks")
    public ResponseEntity<ApiResponse<AvailabilityBlockResponse>> addAvailabilityBlock(
            @PathVariable UUID carId,
            @Valid @RequestBody CreateAvailabilityBlockRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(carAvailabilityService.addAvailabilityBlock(carId, request)));
    }

    @GetMapping("/{carId}/availability-blocks")
    public ResponseEntity<ApiResponse<List<AvailabilityBlockResponse>>> getAvailabilityBlocks(@PathVariable UUID carId) {
        return ResponseEntity.ok(ApiResponse.success(carAvailabilityService.getAvailabilityBlocks(carId)));
    }

    @GetMapping("/{carId}/availability")
    public ResponseEntity<ApiResponse<AvailabilityCheckResponse>> checkAvailability(
            @PathVariable UUID carId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(ApiResponse.success(carAvailabilityService.checkAvailability(carId, startDate, endDate)));
    }

    @GetMapping("/{carId}/validation-snapshot")
    public ResponseEntity<ApiResponse<CarValidationSnapshotResponse>> getValidationSnapshot(@PathVariable UUID carId) {
        return ResponseEntity.ok(ApiResponse.success(carValidationSnapshotService.getValidationSnapshot(carId)));
    }
}
