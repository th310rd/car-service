package com.uzcarshare.carservice.domain.repository;

import com.uzcarshare.carservice.domain.entity.CarAvailabilityBlock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarAvailabilityBlockRepository extends JpaRepository<CarAvailabilityBlock, UUID> {

    List<CarAvailabilityBlock> findAllByCarIdOrderByStartDateAscCreatedAtAsc(UUID carId);

    List<CarAvailabilityBlock> findAllByCarIdAndEndDateGreaterThanEqualAndStartDateLessThanEqual(
            UUID carId,
            LocalDate startDate,
            LocalDate endDate
    );
}
