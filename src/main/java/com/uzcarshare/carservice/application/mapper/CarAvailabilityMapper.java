package com.uzcarshare.carservice.application.mapper;

import com.uzcarshare.carservice.api.request.CreateAvailabilityBlockRequest;
import com.uzcarshare.carservice.api.response.AvailabilityBlockResponse;
import com.uzcarshare.carservice.api.response.AvailabilityCheckResponse;
import com.uzcarshare.carservice.domain.entity.CarAvailabilityBlock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CarAvailabilityMapper {

    public CarAvailabilityBlock toNewEntity(UUID carId, CreateAvailabilityBlockRequest request, String actor, Instant now) {
        CarAvailabilityBlock block = new CarAvailabilityBlock();
        block.setId(UUID.randomUUID());
        block.setCarId(carId);
        block.setStartDate(request.startDate());
        block.setEndDate(request.endDate());
        block.setBlockType(request.blockType());
        block.setReason(request.reason() == null ? null : request.reason().trim());
        block.setExternalReference(request.externalReference() == null ? null : request.externalReference().trim());
        block.markCreated(now, actor);
        return block;
    }

    public AvailabilityBlockResponse toResponse(CarAvailabilityBlock block) {
        return new AvailabilityBlockResponse(
                block.getId(),
                block.getCarId(),
                block.getStartDate(),
                block.getEndDate(),
                block.getBlockType(),
                block.getReason(),
                block.getExternalReference(),
                block.getCreatedAt(),
                block.getCreatedBy(),
                block.getUpdatedAt(),
                block.getUpdatedBy(),
                block.getVersion()
        );
    }

    public AvailabilityCheckResponse toAvailabilityCheckResponse(UUID carId, boolean available, String blockingReason) {
        return new AvailabilityCheckResponse(carId, available, blockingReason);
    }
}
